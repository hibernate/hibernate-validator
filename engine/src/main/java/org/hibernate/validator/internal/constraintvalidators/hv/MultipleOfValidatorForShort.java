package org.hibernate.validator.internal.constraintvalidators.hv;

import org.hibernate.validator.constraints.MultipleOf;

/**
 * @author Koen Aers
 */
public class MultipleOfValidatorForShort extends AbstractModuloValidator<MultipleOf, Short> {

	@Override
	public void initialize(MultipleOf constraintAnnotation) {
		init( constraintAnnotation.value(), 0 );
	}
}
