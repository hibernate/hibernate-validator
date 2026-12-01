//spotless:off
//tag::include[]
package org.hibernate.validator.referenceguide.chapter06.constraintvalidatorshareddata;

import org.hibernate.validator.constraintvalidation.HibernateConstraintValidatorInitializationContext;
//end::include[]

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.ConstraintValidatorInitializationContext;
import jakarta.validation.metadata.ConstraintDescriptor;

//spotless:on
//tag::include[]
public class ZipCodeValidator implements ConstraintValidator<ZipCode, String> {

	private ZipCodeCountryCatalog countryCatalog;

	@Override
	public void initialize(ConstraintDescriptor<ZipCode> constraintDescriptor,
			ConstraintValidatorInitializationContext initializationContext) {
		var hibernateContext = initializationContext.unwrap( HibernateConstraintValidatorInitializationContext.class ); // <1>
		countryCatalog = hibernateContext.getSharedData( ZipCodeCatalog.class ) // <2>
				.country( constraintDescriptor.getAnnotation().countryCode() ); // <3>
	}

	@Override
	public boolean isValid(String zip, ConstraintValidatorContext constraintContext) {
		if ( zip == null ) {
			return true;
		}

		return countryCatalog.contains( zip );
	}
}
//end::include[]
