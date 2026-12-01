//tag::include[]
package org.hibernate.validator.referenceguide.chapter06;

//end::include[]
import java.time.Clock;
import java.time.Instant;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.ConstraintValidatorInitializationContext;
import jakarta.validation.metadata.ConstraintDescriptor;

@SuppressWarnings("unused")
//tag::include[]
public class MyFutureValidator implements ConstraintValidator<MyFuture, Instant> {

	private Clock clock;

	private boolean orPresent;

	@Override
	public void initialize(ConstraintDescriptor<MyFuture> constraintDescriptor,
			ConstraintValidatorInitializationContext initializationContext) {
		this.orPresent = constraintDescriptor.getAnnotation().orPresent();
		this.clock = initializationContext.getClockProvider().getClock();
	}

	@Override
	public boolean isValid(Instant instant, ConstraintValidatorContext constraintContext) {
		//...

		return false;
	}
}
//end::include[]
