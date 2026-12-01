package org.hibernate.validator.test.internal.engine.constraintvalidation;

import java.time.Duration;

import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.metadata.ConstraintDescriptor;

import org.hibernate.validator.constraintvalidation.HibernateConstraintValidator;
import org.hibernate.validator.constraintvalidation.HibernateConstraintValidatorInitializationContext;

public class SimpleHibernateConstraintValidator implements HibernateConstraintValidator<SimpleHibernateConstraintValidatorConstraint, String> {

	private Duration duration;
	private String message;

	@Override
	@Deprecated(since = "10.0")
	public void initialize(ConstraintDescriptor<SimpleHibernateConstraintValidatorConstraint> constraintDescriptor,
			HibernateConstraintValidatorInitializationContext initializationContext) {
		duration = initializationContext.getTemporalValidationTolerance();
	}

	@Override
	public void initialize(SimpleHibernateConstraintValidatorConstraint annotation) {
		message = duration.toString();
	}

	@Override
	public boolean isValid(String value, ConstraintValidatorContext context) {
		context.buildConstraintViolationWithTemplate( message ).addConstraintViolation().disableDefaultConstraintViolation();
		return false;
	}
}
