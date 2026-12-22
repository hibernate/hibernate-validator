package org.hibernate.validator.test.constraints.annotations.hv;

import static org.hibernate.validator.testutil.ConstraintViolationAssert.assertNoViolations;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.assertThat;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.violationOf;

import java.util.List;
import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import org.hibernate.validator.HibernateValidatorConfiguration;
import org.hibernate.validator.cfg.ConstraintMapping;
import org.hibernate.validator.cfg.defs.NoMixedScriptsDef;
import org.hibernate.validator.constraints.NoMixedScripts;
import org.hibernate.validator.test.constraints.annotations.AbstractConstrainedTest;
import org.hibernate.validator.testutil.TestForIssue;
import org.hibernate.validator.testutils.ValidatorUtil;

import org.junit.jupiter.api.Test;

/**
 * @author Andrea Boriero
 */
@TestForIssue(jiraKey = "HV-2335")
public class NoMixedScriptsConstrainedTest extends AbstractConstrainedTest {

	private static final String MIXED = "p\u0430ypal";

	@Test
	public void nullIsValid() {
		Set<ConstraintViolation<Foo>> violations = validator.validate( new Foo( null ) );
		assertNoViolations( violations );
	}

	@Test
	public void singleScriptIsValid() {
		Set<ConstraintViolation<Foo>> violations = validator.validate( new Foo( "paypal" ) );
		assertNoViolations( violations );
	}

	@Test
	public void mixedScriptsAreInvalid() {
		Set<ConstraintViolation<Foo>> violations = validator.validate( new Foo( MIXED ) );
		assertThat( violations ).containsOnlyViolations(
				violationOf( NoMixedScripts.class ).withMessage( "must not mix characters from different scripts" )
		);
	}

	@Test
	public void typeUseAndGetterAreSupported() {
		Set<ConstraintViolation<Baz>> violations = validator.validate( new Baz( MIXED ) );
		assertThat( violations ).containsOnlyViolations(
				violationOf( NoMixedScripts.class ),
				violationOf( NoMixedScripts.class )
		);
	}

	@Test
	public void testProgrammaticDefinition() {
		HibernateValidatorConfiguration configuration = ValidatorUtil.getConfiguration();
		ConstraintMapping mapping = configuration.createConstraintMapping();
		mapping.type( Bar.class )
				.field( "value" )
				.constraint( new NoMixedScriptsDef() );
		configuration.addMapping( mapping );
		Validator programmaticValidator = configuration.buildValidatorFactory().getValidator();

		assertNoViolations( programmaticValidator.validate( new Bar( "paypal" ) ) );

		Set<ConstraintViolation<Bar>> violations = programmaticValidator.validate( new Bar( MIXED ) );
		assertThat( violations ).containsOnlyViolations(
				violationOf( NoMixedScripts.class )
		);
	}

	private static class Foo {

		@NoMixedScripts
		private final String value;

		public Foo(String value) {
			this.value = value;
		}
	}

	private static class Baz {

		private final List<@NoMixedScripts String> values;

		private final StringBuilder builder;

		public Baz(String value) {
			this.values = List.of( "paypal", value );
			this.builder = new StringBuilder( value );
		}

		@NoMixedScripts
		public CharSequence getBuilder() {
			return builder;
		}
	}

	// Intentionally not annotated — used for programmatic definition test
	private static class Bar {

		private final String value;

		public Bar(String value) {
			this.value = value;
		}
	}
}
