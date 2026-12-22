package org.hibernate.validator.internal.engine;

import java.lang.annotation.Annotation;

import jakarta.validation.ConstraintValidator;

import org.hibernate.validator.HibernateValidatorFactory;

/**
 * Internal SPI extending {@link HibernateValidatorFactory} to expose constraint validator resolution
 * and initialization. Not public API.
 * <p>
 * Borrowing ORM's {@code SessionFactoryImplementor} pattern: provides engine-internal capabilities
 * needed by test extensions ({@code @ConstraintSource}) without polluting the public API.
 *
 * @author Koen Aers
 * @since 10.0
 */
public interface ValidatorFactoryImplementor extends HibernateValidatorFactory {

	/**
	 * Resolves and initializes a constraint validator for the given annotation and validated value type.
	 * <p>
	 * This method handles both built-in constraints (whose {@code @Constraint(validatedBy = {})} is empty
	 * and whose validator mapping lives in {@code ConstraintHelper}) and custom constraints. For validators
	 * implementing {@code HibernateConstraintValidator}, HV-specific initialization with a
	 * {@code ConstraintDescriptor} and {@code HibernateConstraintValidatorInitializationContext} is performed.
	 *
	 * @param validatedValueType the type of the value to be validated
	 * @param annotation the constraint annotation instance
	 * @param <A> the annotation type
	 * @param <T> the validated value type
	 * @return an initialized constraint validator
	 * @throws IllegalArgumentException if no matching validator is found for the given type and annotation
	 */
	<A extends Annotation, T> ConstraintValidator<A, T> getInitializedValidator(
			Class<T> validatedValueType,
			A annotation);
}
