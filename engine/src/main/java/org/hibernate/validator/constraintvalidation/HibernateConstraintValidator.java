package org.hibernate.validator.constraintvalidation;

import java.lang.annotation.Annotation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorFactory;
import jakarta.validation.ConstraintValidatorInitializationContext;
import jakarta.validation.metadata.ConstraintDescriptor;

import org.hibernate.validator.Incubating;

/**
 * Hibernate Validator specific extension to the {@link ConstraintValidator} contract.
 *
 * @param <A> The constraint annotation type this validator applies to.
 * @param <T> The target type this validator can validate.
 * @author Marko Bekhta
 * @since 6.0.5
 */
@Incubating
public interface HibernateConstraintValidator<A extends Annotation, T> extends ConstraintValidator<A, T> {

	/**
	 * Calls the Hibernate Validator initialization overload, followed by the Jakarta Validation
	 * default implementation, which calls {@link #initialize(Annotation)}.
	 */
	@Override
	default void initialize(ConstraintDescriptor<A> constraintDescriptor, ConstraintValidatorInitializationContext initializationContext) {
		initialize( constraintDescriptor, initializationContext.unwrap( HibernateConstraintValidatorInitializationContext.class ) );
		ConstraintValidator.super.initialize( constraintDescriptor, initializationContext );
	}

	/**
	 * Initializes the validator with Hibernate Validator-specific contextual information.
	 * The default implementation of
	 * {@link #initialize(ConstraintDescriptor, ConstraintValidatorInitializationContext)} calls this method
	 * before {@link #initialize(Annotation)}.
	 *
	 * @param constraintDescriptor a constraint descriptor for a given constraint declaration
	 * @param initializationContext an initialization context for a current {@link ConstraintValidatorFactory}
	 * @deprecated Override {@link #initialize(ConstraintDescriptor, ConstraintValidatorInitializationContext)}
	 * and unwrap the context to {@link HibernateConstraintValidatorInitializationContext}.
	 */
	@Deprecated(since = "10.0")
	default void initialize(ConstraintDescriptor<A> constraintDescriptor, HibernateConstraintValidatorInitializationContext initializationContext) {
	}

	/**
	 * Releases any resources held by this validator (e.g. {@link org.hibernate.validator.bean.BeanHolder} instances).
	 * <p>
	 * Called when the constraint validator is evicted from the cache or when the {@link ConstraintValidatorFactory} is closed.
	 *
	 * @since 9.2.0
	 */
	default void close() {
	}
}
