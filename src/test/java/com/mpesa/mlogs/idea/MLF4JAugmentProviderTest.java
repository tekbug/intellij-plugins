package com.mpesa.mlogs.idea;

import com.intellij.psi.PsiAnnotation;
import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiField;
import com.intellij.psi.PsiModifier;
import com.intellij.testFramework.LightProjectDescriptor;
import com.intellij.testFramework.fixtures.LightJavaCodeInsightFixtureTestCase;
import org.jetbrains.annotations.NotNull;

public class MLF4JAugmentProviderTest extends LightJavaCodeInsightFixtureTestCase {

    @Override
    protected @NotNull LightProjectDescriptor getProjectDescriptor() {
        return JAVA_21;
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        myFixture.addClass("""
                package com.mpesa.mlogs.annotation;
                import java.lang.annotation.*;
                @Target(ElementType.TYPE)
                @Retention(RetentionPolicy.RUNTIME)
                public @interface MLF4J {
                    String topic() default "";
                }
                """);
        myFixture.addClass("""
                package com.mpesa.mlogs;
                public interface EventBuilder {
                    EventBuilder field(String key, Object value);
                    EventBuilder user(String userId);
                    EventBuilder tenant(String tenantId);
                    EventBuilder captureArgs(Object... args);
                    EventBuilder cause(Throwable throwable);
                    void log();
                    void log(String message);
                    void log(String format, Object... args);
                }
                """);
        myFixture.addClass("""
                package com.mpesa.mlogs;
                public interface MLogger {
                    String name();
                    EventBuilder atInfo();
                    EventBuilder atInfo(String format, Object... args);
                    EventBuilder atWarn();
                    EventBuilder atWarn(String format, Object... args);
                    void info(String message);
                    void warn(String format, Object... args);
                }
                """);
    }

    public void testClassEnumAndRecordResolveLoggerWithZeroErrors() {
        myFixture.configureByText("TransferService.java", """
                package com.example;
                import com.mpesa.mlogs.annotation.MLF4J;

                @MLF4J
                public class TransferService {
                    public void transfer(String method) {
                        logger.atWarn("Context failed at: {}", method).log();
                        logger.warn("Context failed at: {}", method);
                        logger.atInfo().field("k", "v").user("u").tenant("t").captureArgs(method).log("ok");
                    }

                    @MLF4J
                    public enum State {
                        OK;
                        public void announce() {
                            logger.info("ok");
                        }
                    }

                    @MLF4J(topic = "audit.receipts")
                    public record Receipt(String id) {
                        public void emit() {
                            logger.atInfo("issued {}", id).log();
                        }
                    }
                }
                """);

        myFixture.checkHighlighting(true, false, false);

        PsiClass serviceClass = myFixture.findClass("com.example.TransferService");
        PsiField loggerField = serviceClass.findFieldByName("logger", false);
        assertNotNull("Expected synthetic logger field", loggerField);
        assertTrue(loggerField.hasModifierProperty(PsiModifier.PRIVATE));
        assertTrue(loggerField.hasModifierProperty(PsiModifier.STATIC));
        assertTrue(loggerField.hasModifierProperty(PsiModifier.FINAL));
        assertEquals("com.mpesa.mlogs.MLogger", loggerField.getType().getCanonicalText());
        assertInstanceOf(loggerField.getNavigationElement(), PsiAnnotation.class);
    }

    public void testInterfaceReportsErrorAndGetsNoLoggerField() {
        myFixture.configureByText("BadInterface.java", """
                package com.example;
                import com.mpesa.mlogs.annotation.MLF4J;

                <error descr="@MLF4J is only supported on classes, enums, and records">@MLF4J</error>
                public interface BadInterface {}
                """);
        myFixture.checkHighlighting(false, false, false);
        PsiClass iface = myFixture.findClass("com.example.BadInterface");
        assertNull(iface.findFieldByName("logger", false));
    }

    public void testExistingLoggerFieldWarnsAndIsPreserved() {
        myFixture.configureByText("CustomLogger.java", """
                package com.example;
                import com.mpesa.mlogs.MLogger;
                import com.mpesa.mlogs.annotation.MLF4J;

                <warning descr="Field 'logger' already exists on CustomLogger; @MLF4J generation will be skipped">@MLF4J</warning>
                public class CustomLogger {
                    private static final MLogger logger = null;
                    public void run() {
                        logger.info("custom");
                    }
                }
                """);
        myFixture.checkHighlighting(true, false, false);
        PsiClass cls = myFixture.findClass("com.example.CustomLogger");
        assertEquals(1, cls.getFields().length);
    }
}
