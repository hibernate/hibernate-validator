package org.hibernate.validator.test.internal.constraintvalidators.hv;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.assertNoViolations;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.assertThat;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.violationOf;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import java.util.stream.Stream;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import org.hibernate.validator.HibernateValidator;
import org.hibernate.validator.HibernateValidatorConfiguration;
import org.hibernate.validator.cfg.ConstraintMapping;
import org.hibernate.validator.cfg.defs.WordCountDef;
import org.hibernate.validator.constraints.WordCount;
import org.hibernate.validator.internal.constraintvalidators.hv.WordCountValidator;
import org.hibernate.validator.internal.util.annotation.ConstraintAnnotationDescriptor;
import org.hibernate.validator.testutils.ValidatorUtil;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Tests the {@link WordCountValidator}.
 *
 * @author Koen Aers
 */
public class WordCountValidatorTest {

	@ParameterizedTest
	@MethodSource("validData")
	public void testValid(String value) {
		WordCountValidator validator = createValidator( 2, 4 );
		assertTrue( validator.isValid( value, null ) );
	}

	private static Stream<Arguments> validData() {
		return Stream.of(
				Arguments.of( (String) null ),
				Arguments.of( "hello world" ),
				Arguments.of( "one two three" ),
				Arguments.of( "one two three four" ),
				Arguments.of( "  hello   world  " )
		);
	}

	@ParameterizedTest
	@MethodSource("invalidData")
	public void testInvalid(String value) {
		WordCountValidator validator = createValidator( 2, 4 );
		assertFalse( validator.isValid( value, null ) );
	}

	private static Stream<Arguments> invalidData() {
		return Stream.of(
				Arguments.of( "" ),
				Arguments.of( "   " ),
				Arguments.of( "single" ),
				Arguments.of( "one two three four five" )
		);
	}

	@Test
	public void testMinOnly() {
		WordCountValidator validator = createValidator( 3, Integer.MAX_VALUE );
		assertFalse( validator.isValid( "one two", null ) );
		assertTrue( validator.isValid( "one two three", null ) );
		assertTrue( validator.isValid( "one two three four five six", null ) );
	}

	@Test
	public void testMaxOnly() {
		WordCountValidator validator = createValidator( 0, 3 );
		assertTrue( validator.isValid( "", null ) );
		assertTrue( validator.isValid( "one", null ) );
		assertTrue( validator.isValid( "one two three", null ) );
		assertFalse( validator.isValid( "one two three four", null ) );
	}

	@Test
	public void testMultipleWhitespaceCharacters() {
		WordCountValidator validator = createValidator( 2, 3 );
		assertTrue( validator.isValid( "hello\tworld", null ) );
		assertTrue( validator.isValid( "hello\nworld", null ) );
		assertTrue( validator.isValid( "hello   world", null ) );
	}

	@Test
	public void testNegativeMinValue() {
		assertThatThrownBy( () -> createValidator( -1, 1 ) )
				.isInstanceOf( IllegalArgumentException.class );
	}

	@Test
	public void testNegativeMaxValue() {
		assertThatThrownBy( () -> createValidator( 1, -1 ) )
				.isInstanceOf( IllegalArgumentException.class );
	}

	@Test
	public void testMaxLessThanMin() {
		assertThatThrownBy( () -> createValidator( 5, 4 ) )
				.isInstanceOf( IllegalArgumentException.class );
	}

	@Test
	public void testProgrammaticDefinition() {
		HibernateValidatorConfiguration config = ValidatorUtil.getConfiguration( HibernateValidator.class );
		ConstraintMapping mapping = config.createConstraintMapping();
		mapping.type( Bar.class )
				.field( "text" )
				.constraint( new WordCountDef().min( 2 ).max( 4 ) );
		config.addMapping( mapping );
		Validator programmaticValidator = config.buildValidatorFactory().getValidator();

		Set<ConstraintViolation<Bar>> violations = programmaticValidator.validate( new Bar( "one two three" ) );
		assertNoViolations( violations );

		violations = programmaticValidator.validate( new Bar( null ) );
		assertNoViolations( violations );

		violations = programmaticValidator.validate( new Bar( "single" ) );
		assertThat( violations ).containsOnlyViolations( violationOf( WordCount.class ) );
	}

	private WordCountValidator createValidator(int min, int max) {
		ConstraintAnnotationDescriptor.Builder<WordCount> descriptorBuilder = new ConstraintAnnotationDescriptor.Builder<>( WordCount.class );
		descriptorBuilder.setAttribute( "min", min );
		descriptorBuilder.setAttribute( "max", max );
		WordCount annotation = descriptorBuilder.build().getAnnotation();
		WordCountValidator validator = new WordCountValidator();
		validator.initialize( annotation );
		return validator;
	}

	private static class Bar {

		private final String text;

		public Bar(String text) {
			this.text = text;
		}
	}
}
