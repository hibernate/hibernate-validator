package org.hibernate.validator.internal.constraintvalidators.hv.password;

import java.util.Arrays;
import java.util.List;

import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.ConstraintValidatorInitializationContext;
import jakarta.validation.metadata.ConstraintDescriptor;

import org.hibernate.validator.bean.BeanHolder;
import org.hibernate.validator.constraints.PasswordPolicy;
import org.hibernate.validator.constraintvalidation.HibernateConstraintValidator;
import org.hibernate.validator.constraintvalidation.HibernateConstraintValidatorInitializationContext;
import org.hibernate.validator.spi.password.PasswordPolicyRule;

public class PasswordPolicyValidatorForCharSequence implements HibernateConstraintValidator<PasswordPolicy, CharSequence> {

	private BeanHolder<List<PasswordPolicyRule>> rulesHolder;

	@Override
	public void initialize(ConstraintDescriptor<PasswordPolicy> constraintDescriptor,
			ConstraintValidatorInitializationContext context) {
		HibernateConstraintValidatorInitializationContext initializationContext = context.unwrap( HibernateConstraintValidatorInitializationContext.class );
		this.rulesHolder = PasswordPolicyValidationHelper.buildRules( constraintDescriptor, initializationContext );
	}

	@Override
	public boolean isValid(CharSequence value, ConstraintValidatorContext context) {
		if ( value == null ) {
			return true;
		}

		char[] chars = PasswordPolicyValidationHelper.toCharArray( value );
		try {
			return PasswordPolicyValidationHelper.validate( PasswordPolicyValidationHelper.createContext( chars ), rulesHolder.get(), context );
		}
		finally {
			Arrays.fill( chars, '\0' );
		}
	}

	@Override
	public void close() {
		if ( rulesHolder != null ) {
			rulesHolder.close();
		}
	}
}
