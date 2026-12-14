package org.hibernate.validator.test.internal.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.Validation;

import org.hibernate.validator.HibernateValidator;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.internal.engine.ValidatorFactoryImplementor;
import org.hibernate.validator.internal.util.annotation.ConstraintAnnotationDescriptor;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link ValidatorFactoryImplementor}.
 *
 * @author Koen Aers
 */
public class ValidatorFactoryImplementorTest {

	private ValidatorFactoryImplementor validatorFactory;

	@BeforeEach
	public void setUp() {
		validatorFactory = Validation.byProvider( HibernateValidator.class )
				.configure()
				.buildValidatorFactory()
				.unwrap( ValidatorFactoryImplementor.class );
	}

	@AfterEach
	public void tearDown() {
		validatorFactory.close();
	}

	@Test
	public void canUnwrapToValidatorFactoryImplementor() {
		assertThat( validatorFactory ).isNotNull();
	}

	@Test
	public void canResolveBuiltInConstraintValidator() {
		ConstraintAnnotationDescriptor.Builder<Length> builder = new ConstraintAnnotationDescriptor.Builder<>( Length.class );
		builder.setAttribute( "min", 1 );
		builder.setAttribute( "max", 10 );
		Length annotation = builder.build().getAnnotation();

		ConstraintValidator<Length, String> validator = validatorFactory.getInitializedValidator( String.class, annotation );

		assertThat( validator ).isNotNull();
		assertThat( validator.isValid( "hello", null ) ).isTrue();
		assertThat( validator.isValid( "", null ) ).isFalse();
	}

	@Test
	public void throwsForUnsupportedType() {
		ConstraintAnnotationDescriptor.Builder<Length> builder = new ConstraintAnnotationDescriptor.Builder<>( Length.class );
		builder.setAttribute( "min", 1 );
		builder.setAttribute( "max", 10 );
		Length annotation = builder.build().getAnnotation();

		assertThatThrownBy( () -> validatorFactory.getInitializedValidator( Integer.class, annotation ) )
				.isInstanceOf( Exception.class );
	}
}
