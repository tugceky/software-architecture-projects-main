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

import java.math.BigInteger;
import java.util.List;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.checks.hexagonal.adapter.out.CheckstyleViolationReporterAdapter;
import com.puppycrawl.tools.checkstyle.checks.hexagonal.domain.model.CheckRequest;
import com.puppycrawl.tools.checkstyle.checks.hexagonal.domain.model.ViolationResult;
import com.puppycrawl.tools.checkstyle.checks.hexagonal.domain.model.ViolationType;
import com.puppycrawl.tools.checkstyle.checks.hexagonal.port.in.MetricsCheckUseCase;

/**
 * Checkstyle-specific input adapter for metrics checks.
 */
public class CheckstyleMetricsInputAdapter {

    /** Inbound use case port. */
    private final MetricsCheckUseCase metricsCheckUseCase;

    /** Checkstyle-specific output adapter for source reference registration. */
    private final CheckstyleViolationReporterAdapter violationReporterAdapter;

    /**
     * Creates adapter instance.
     *
     * @param metricsCheckUseCase use case implementation
     * @param violationReporterAdapter output adapter implementation
     */
    public CheckstyleMetricsInputAdapter(MetricsCheckUseCase metricsCheckUseCase,
                                         CheckstyleViolationReporterAdapter violationReporterAdapter) {
        this.metricsCheckUseCase = metricsCheckUseCase;
        this.violationReporterAdapter = violationReporterAdapter;
    }

    /**
     * Delegates AST-based metrics violation reporting to metrics use case.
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
            ViolationType.METRICS,
            checkName,
            filePath,
            messageKey,
            0,
            0,
            null,
            sourceReferenceId,
            messageArguments);
        final List<ViolationResult> violations = metricsCheckUseCase.validate(request);
        violationReporterAdapter.clearSourceReference(sourceReferenceId);
        return violations;
    }

    /**
     * Delegates CyclomaticComplexity violation reporting to metrics use case.
     *
     * @param filePath source file path
     * @param ast method/ctor ast node
     * @param messageKey violation message key
     * @param currentValue computed cyclomatic complexity
     * @param maxAllowedValue configured max allowed complexity
     * @return violations list
     */
    public List<ViolationResult> reportCyclomaticComplexity(String filePath,
                                                            DetailAST ast,
                                                            String messageKey,
                                                            BigInteger currentValue,
                                                            BigInteger maxAllowedValue) {
        return reportAstViolation(
            "CyclomaticComplexityCheck", filePath, ast, messageKey, currentValue,
            maxAllowedValue);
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
}
