package com.mpesa.mlogs.idea;

import com.intellij.lang.annotation.AnnotationHolder;
import com.intellij.lang.annotation.Annotator;
import com.intellij.lang.annotation.HighlightSeverity;
import com.intellij.psi.PsiAnnotation;
import com.intellij.psi.PsiElement;
import com.intellij.psi.impl.source.PsiExtensibleClass;
import org.jetbrains.annotations.NotNull;

public final class MLF4JAnnotator implements Annotator {

    @Override
    public void annotate(@NotNull PsiElement element, @NotNull AnnotationHolder holder) {
        if (!(element instanceof PsiAnnotation annotation)) {
            return;
        }
        if (!MLF4JAugmentProvider.MLF4J_FQN.equals(annotation.getQualifiedName())) {
            return;
        }
        PsiElement owner = annotation.getOwner() instanceof PsiElement ownerEl
                ? ownerEl.getParent() : null;
        if (!(owner instanceof PsiExtensibleClass psiClass)) {
            return;
        }
        if (psiClass.isInterface() || psiClass.isAnnotationType()) {
            holder.newAnnotation(HighlightSeverity.ERROR,
                            "@MLF4J is only supported on classes, enums, and records")
                    .range(annotation)
                    .create();
            return;
        }
        if (MLF4JAugmentProvider.hasOwnField(psiClass, MLF4JAugmentProvider.LOGGER_FIELD)) {
            holder.newAnnotation(HighlightSeverity.WARNING,
                            "Field 'logger' already exists on " + psiClass.getName()
                                    + "; @MLF4J generation will be skipped")
                    .range(annotation)
                    .create();
        }
    }
}
