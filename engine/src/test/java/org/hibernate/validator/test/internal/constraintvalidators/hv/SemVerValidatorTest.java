package org.hibernate.validator.test.internal.constraintvalidators.hv;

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
import org.hibernate.validator.cfg.defs.SemVerDef;
import org.hibernate.validator.constraints.SemVer;
import org.hibernate.validator.internal.constraintvalidators.hv.SemVerValidator;
import org.hibernate.validator.testutils.ValidatorUtil;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Tests the {@link SemVerValidator}.
 *
 * @author Koen Aers
 */
public class SemVerValidatorTest {

	private final SemVerValidator validator = new SemVerValidator();

	@ParameterizedTest
	@MethodSource("validVersions")
	public void testValid(String value) {
		assertTrue( validator.isValid( value, null ) );
	}

	private static Stream<Arguments> validVersions() {
		return Stream.of(
				Arguments.of( (String) null ),
				Arguments.of( "0.0.0" ),
				Arguments.of( "1.0.0" ),
				Arguments.of( "1.2.3" ),
				Arguments.of( "10.20.30" ),
				Arguments.of( "1.0.0-alpha" ),
				Arguments.of( "1.0.0-alpha.1" ),
				Arguments.of( "1.0.0-0.3.7" ),
				Arguments.of( "1.0.0-x.7.z.92" ),
				Arguments.of( "1.0.0+build.1" ),
				Arguments.of( "1.0.0-beta+build.123" ),
				Arguments.of( "1.0.0+20130313144700" ),
				Arguments.of( "1.0.0-alpha+001" ),
				Arguments.of( "1.0.0-alpha.1+001" ),
				Arguments.of( "0.0.4" ),
				Arguments.of( "1.1.2-prerelease+meta" ),
				Arguments.of( "1.0.0-alpha-a.b-c-somethinglong+build.1-aef.1-its-okay" )
		);
	}

	@ParameterizedTest
	@MethodSource("invalidVersions")
	public void testInvalid(String value) {
		assertFalse( validator.isValid( value, null ) );
	}

	private static Stream<Arguments> invalidVersions() {
		return Stream.of(
				Arguments.of( "" ),
				Arguments.of( "1" ),
				Arguments.of( "1.2" ),
				Arguments.of( "1.2.3.4" ),
				Arguments.of( "01.0.0" ),
				Arguments.of( "1.02.0" ),
				Arguments.of( "1.0.03" ),
				Arguments.of( "1.0.0-" ),
				Arguments.of( "1.0.0+" ),
				Arguments.of( "1.0.0-01" ),
				Arguments.of( "not.a.version" ),
				Arguments.of( "v1.0.0" ),
				Arguments.of( "1.0" ),
				Arguments.of( "1.0.0.0" ),
				Arguments.of( "-1.0.0" ),
				Arguments.of( "1.0.0-alpha..1" )
		);
	}

	@Test
	public void testPreReleaseWithLeadingZeroNumericIdentifier() {
		assertFalse( validator.isValid( "1.0.0-01", null ) );
		assertTrue( validator.isValid( "1.0.0-0", null ) );
		assertTrue( validator.isValid( "1.0.0-0a", null ) );
	}

	@Test
	public void testProgrammaticDefinition() throws Exception {
		HibernateValidatorConfiguration config = ValidatorUtil.getConfiguration( HibernateValidator.class );
		ConstraintMapping mapping = config.createConstraintMapping();
		mapping.type( Foo.class )
				.field( "string" )
				.constraint( new SemVerDef() );
		config.addMapping( mapping );
		Validator programmaticValidator = config.buildValidatorFactory().getValidator();

		Set<ConstraintViolation<Foo>> violations = programmaticValidator.validate( new Foo( "1.0.0" ) );
		assertNoViolations( violations );

		violations = programmaticValidator.validate( new Foo( null ) );
		assertNoViolations( violations );

		violations = programmaticValidator.validate( new Foo( "not.a.version" ) );
		assertThat( violations ).containsOnlyViolations( violationOf( SemVer.class ) );
	}

	private static class Foo {

		private final String string;

		public Foo(String string) {
			this.string = string;
		}
	}
}
