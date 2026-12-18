package org.hibernate.validator.test.constraints.annotations.hv;

import static java.lang.Character.UnicodeScript.GREEK;
import static java.lang.Character.UnicodeScript.LATIN;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.assertNoViolations;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.assertThat;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.violationOf;
import static org.hibernate.validator.testutils.ValidatorUtil.getConfiguration;

import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import org.hibernate.validator.HibernateValidatorConfiguration;
import org.hibernate.validator.cfg.ConstraintMapping;
import org.hibernate.validator.cfg.defs.UnicodeScriptDef;
import org.hibernate.validator.constraints.UnicodeScript;
import org.hibernate.validator.test.constraints.annotations.AbstractConstrainedTest;
import org.hibernate.validator.testutil.TestForIssue;

import org.junit.jupiter.api.Test;

/**
 * Test to make sure that elements annotated with {@link UnicodeScript} are validated.
 *
 * @author Andrea Boriero
 * @since 10.0
 */
@TestForIssue(jiraKey = "HV-2333")
public class UnicodeScriptConstrainedTest extends AbstractConstrainedTest {

	private static final String MESSAGE = "must only contain characters from the following Unicode scripts: [LATIN, GREEK]";

	@Test
	public void testValid() {
		assertNoViolations( validator.validate( new Foo( "Anna \u03B1 2" ) ) );
		assertNoViolations( validator.validate( new Foo( "" ) ) );
		assertNoViolations( validator.validate( new Foo( null ) ) );
	}

	@Test
	public void testInvalid() {
		Set<ConstraintViolation<Foo>> violations = validator.validate( new Foo( "Ann\u0430" ) );
		assertThat( violations ).containsOnlyViolations(
				violationOf( UnicodeScript.class ).withMessage( MESSAGE )
		);
	}

	@Test
	public void testProgrammaticDefinition() {
		HibernateValidatorConfiguration configuration = getConfiguration();
		ConstraintMapping mapping = configuration.createConstraintMapping();
		mapping.type( Bar.class )
				.field( "value" )
				.constraint( new UnicodeScriptDef().value( LATIN, GREEK ) );
		Validator programmaticValidator = configuration.addMapping( mapping ).buildValidatorFactory().getValidator();

		assertNoViolations( programmaticValidator.validate( new Bar( "Anna" ) ) );
		assertThat( programmaticValidator.validate( new Bar( "Ann\u0430" ) ) ).containsOnlyViolations(
				violationOf( UnicodeScript.class ).withMessage( MESSAGE )
		);
	}

	private static class Foo {

		@UnicodeScript({ LATIN, GREEK })
		private final String value;

		public Foo(String value) {
			this.value = value;
		}
	}

	private static class Bar {

		private final String value;

		public Bar(String value) {
			this.value = value;
		}
	}
}
