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

package com.puppycrawl.tools.checkstyle.checks.hexagonal.adapter.out;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.AbstractViolationReporter;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.checks.hexagonal.domain.model.ViolationResult;
import com.puppycrawl.tools.checkstyle.checks.hexagonal.port.out.ViolationReporterPort;

/**
 * Checkstyle-specific output adapter for reporting violations.
 */
public class CheckstyleViolationReporterAdapter implements ViolationReporterPort {

    /** Owner reporter used for logging. */
    private final AbstractViolationReporter ownerReporter;

    /** AST source references registered by input adapters. */
    private final Map<String, DetailAST> astSourceReferences = new HashMap<>();

    /** Line source references registered by input adapters. */
    private final Map<String, Integer> lineSourceReferences = new HashMap<>();

    /**
     * Creates adapter instance.
     *
     * @param ownerReporter checkstyle reporter instance to report through
     */
    public CheckstyleViolationReporterAdapter(AbstractViolationReporter ownerReporter) {
        this.ownerReporter = ownerReporter;
    }

    /**
     * Registers AST source reference for later reporting.
     *
     * @param sourceReferenceId source reference id
     * @param ast source ast node
     */
    public void registerAstSourceReference(String sourceReferenceId, DetailAST ast) {
        astSourceReferences.put(sourceReferenceId, ast);
    }

    /**
     * Registers line source reference for later reporting.
     *
     * @param sourceReferenceId source reference id
     * @param lineNumber source line number
     */
    public void registerLineSourceReference(String sourceReferenceId, int lineNumber) {
        lineSourceReferences.put(sourceReferenceId, lineNumber);
    }

    /**
     * Registers source reference for later reporting.
     *
     * @param sourceReferenceId source reference id
     * @param ast source ast node
     */
    public void registerSourceReference(String sourceReferenceId, DetailAST ast) {
        registerAstSourceReference(sourceReferenceId, ast);
    }

    /**
     * Clears source reference.
     *
     * @param sourceReferenceId source reference id
     */
    public void clearSourceReference(String sourceReferenceId) {
        astSourceReferences.remove(sourceReferenceId);
        lineSourceReferences.remove(sourceReferenceId);
    }

    @Override
    public void report(List<ViolationResult> violations) {
        for (ViolationResult violation : violations) {
            final String sourceReferenceId = violation.sourceReferenceId();
            final DetailAST ast = astSourceReferences.remove(sourceReferenceId);
            final Integer lineNumber = lineSourceReferences.remove(sourceReferenceId);

            if (ast != null && ownerReporter instanceof AbstractCheck ownerCheck) {
                ownerCheck.log(ast, violation.messageKey(), violation.messageArguments());
            }
            else if (lineNumber != null) {
                ownerReporter.log(lineNumber, violation.messageKey(), violation.messageArguments());
            }
        }
    }
}
