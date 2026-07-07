package com.creditengine.rules;

import com.creditengine.domain.LoanApplication;

/**
 * A single hard-decline rule. Rules fire in salience order; the first
 * rule that fails short-circuits the application before it ever reaches
 * the statistical model — a fraud-flagged applicant should never pay
 * for model inference.
 */
public interface HardRule {

    String code();

    int salience();

    boolean passes(LoanApplication application);
}
