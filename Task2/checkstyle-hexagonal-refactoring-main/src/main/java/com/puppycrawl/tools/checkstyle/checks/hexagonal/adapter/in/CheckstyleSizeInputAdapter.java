///////////////////////////////////////////////////////////////////////////////////////////////
// checkstyle: Checks Java source code and other text files for adherence to a set of rules.
// Copyright (C) 2001-2026 the original author or authors.
//
// This library is free software; you can redistribute it and/or
// modify it under the terms of the GNU Lesser General Public
// License as published by the Free Software Foundation; either
// version 2.1 of the License, or (at your option) any later version.
//
// This library is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
///////////////////////////////////////////////////////////////////////////////////////////////

package com.puppycrawl.tools.checkstyle.checks.hexagonal.adapter.in;

import java.util.List;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.checks.hexagonal.adapter.out.CheckstyleViolationReporterAdapter;
import com.puppycrawl.tools.checkstyle.checks.hexagonal.domain.model.CheckRequest;
import com.puppycrawl.tools.checkstyle.checks.hexagonal.domain.model.ViolationResult;
import com.puppycrawl.tools.checkstyle.checks.hexagonal.domain.model.ViolationType;
import com.puppycrawl.tools.checkstyle.checks.hexagonal.port.in.SizeViolationCheckUseCase;

/**
 * Checkstyle-specific input adapter for size checks.
 */
public class CheckstyleSizeInputAdapter {

    /** Inbound use case port. */
    private final SizeViolationCheckUseCase sizeViolationCheckUseCase;

    /** Checkstyle-specific output adapter for source reference registration. */
    private final CheckstyleViolationReporterAdapter violationReporterAdapter;

    /**
     * Creates adapter instance.
     *
     * @param sizeViolationCheckUseCase use case implementation
     * @param violationReporterAdapter output adapter implementation
     */
    public CheckstyleSizeInputAdapter(SizeViolationCheckUseCase sizeViolationCheckUseCase,
                                      CheckstyleViolationReporterAdapter violationReporterAdapter) {
        this.sizeViolationCheckUseCase = sizeViolationCheckUseCase;
        this.violationReporterAdapter = violationReporterAdapter;
    }

    /**
     * Delegates AST-based size violation reporting to size use case.
     *
     * @param checkName check class name
     * @param filePath source file path
     * @param ast source ast node
     * @param messageKey violation message key
     * @param messageArguments violation message arguments
     * @return violations list
     */
    public List<ViolationResult> reportAstViolation(String checkName,
                                                    String filePath,
                                                    DetailAST ast,
                                                    String messageKey,
                                                    Object... messageArguments) {
        final String sourceReferenceId = createAstSourceReferenceId(checkName, filePath, ast);
        violationReporterAdapter.registerAstSourceReference(sourceReferenceId, ast);

        final CheckRequest request = new CheckRequest(
            ViolationType.SIZE,
            checkName,
            filePath,
            messageKey,
            0,
            0,
            null,
            sourceReferenceId,
            messageArguments);
        final List<ViolationResult> violations = sizeViolationCheckUseCase.validate(request);
        violationReporterAdapter.clearSourceReference(sourceReferenceId);
        return violations;
    }

    /**
     * Delegates line-based size violation reporting to size use case.
     *
     * @param checkName check class name
     * @param lineNumber source line number
     * @param messageKey violation message key
     * @param messageArguments violation message arguments
     * @return violations list
     */
    public List<ViolationResult> reportLineViolation(String checkName,
                                                     int lineNumber,
                                                     String messageKey,
                                                     Object... messageArguments) {
        final String sourceReferenceId = createLineSourceReferenceId(checkName, lineNumber);
        violationReporterAdapter.registerLineSourceReference(sourceReferenceId, lineNumber);

        final CheckRequest request = new CheckRequest(
            ViolationType.SIZE,
            checkName,
            "",
            messageKey,
            0,
            0,
            null,
            sourceReferenceId,
            messageArguments);
        final List<ViolationResult> violations = sizeViolationCheckUseCase.validate(request);
        violationReporterAdapter.clearSourceReference(sourceReferenceId);
        return violations;
    }

    /**
     * Delegates MethodLength validation request to size use case.
     *
     * @param filePath source file path
     * @param ast method/ctor ast node
     * @param messageKey violation message key
     * @param measuredLength measured method size
     * @param maxAllowedLength configured max allowed size
     * @param elementName method or constructor name
     * @return violations list
     */
    public List<ViolationResult> validateMethodLength(String filePath,
                                                      DetailAST ast,
                                                      String messageKey,
                                                      int measuredLength,
                                                      int maxAllowedLength,
                                                      String elementName) {
        final String sourceReferenceId = createAstSourceReferenceId(
            "MethodLengthCheck", filePath, ast);
        violationReporterAdapter.registerAstSourceReference(sourceReferenceId, ast);

        final CheckRequest request = new CheckRequest(
            ViolationType.SIZE,
            "MethodLengthCheck",
            filePath,
            messageKey,
            measuredLength,
            maxAllowedLength,
            elementName,
            sourceReferenceId,
            null);
        final List<ViolationResult> violations = sizeViolationCheckUseCase.validate(request);
        violationReporterAdapter.clearSourceReference(sourceReferenceId);
        return violations;
    }

    /**
     * Delegates ParameterNumber violation reporting to size use case.
     *
     * @param filePath source file path
     * @param nameAst method/ctor name ast node
     * @param messageKey violation message key
     * @param maxAllowedNumber configured max allowed parameter count
     * @param actualParameterCount actual parameter count
     * @return violations list
     */
    public List<ViolationResult> reportParameterNumber(String filePath,
                                                       DetailAST nameAst,
                                                       String messageKey,
                                                       int maxAllowedNumber,
                                                       int actualParameterCount) {
        return reportAstViolation(
            "ParameterNumberCheck", filePath, nameAst, messageKey, maxAllowedNumber,
            actualParameterCount);
    }

    /**
     * Creates adapter-local id to reconnect domain result to source AST.
     *
     * @param checkName check class name
     * @param filePath source file path
     * @param ast method/ctor ast node
     * @return source reference id
     */
    private static String createAstSourceReferenceId(String checkName, String filePath,
                                                     DetailAST ast) {
        return checkName + ':' + filePath + ':' + ast.getLineNo() + ':' + ast.getColumnNo();
    }

    /**
     * Creates adapter-local id to reconnect domain result to source line.
     *
     * @param checkName check class name
     * @param lineNumber source line number
     * @return source reference id
     */
    private static String createLineSourceReferenceId(String checkName, int lineNumber) {
        return checkName + ':' + lineNumber;
    }
}
