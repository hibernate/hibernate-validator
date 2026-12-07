package org.hibernate.validator.internal.engine;

import java.time.Duration;

import org.hibernate.validator.internal.engine.validationcontext.ValidatorScopedContext;
import org.hibernate.validator.messageinterpolation.ExpressionLanguageFeatureLevel;
import org.hibernate.validator.messageinterpolation.MessageParameterEscaping;

/**
 * Shared settings for tests that exercise constraint validators without bootstrapping a validator factory.
 */
public final class TestValidatorScopedContext {

	public static final ValidatorScopedContext INSTANCE = new ValidatorScopedContext(
			new ValidatorFactoryScopedContext(
					null, null, null, DefaultClockProvider.INSTANCE, Duration.ZERO, null,
					false, false, false, false, null,
					ExpressionLanguageFeatureLevel.BEAN_PROPERTIES, ExpressionLanguageFeatureLevel.NONE, MessageParameterEscaping.ESCAPE,
					null, null
			), null, null
	);

	private TestValidatorScopedContext() {
	}
}
