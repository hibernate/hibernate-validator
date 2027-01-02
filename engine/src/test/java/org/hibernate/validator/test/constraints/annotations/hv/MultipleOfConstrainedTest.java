package org.hibernate.validator.test.constraints.annotations.hv;

import static org.hibernate.validator.testutil.ConstraintViolationAssert.assertNoViolations;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.assertThat;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.violationOf;

import java.util.Set;

import jakarta.validation.ConstraintViolation;

import org.hibernate.validator.constraints.MultipleOf;
import org.hibernate.validator.test.constraints.annotations.AbstractConstrainedTest;
import org.hibernate.validator.testutil.TestForIssue;

import org.junit.jupiter.api.Test;

/**
 * @author Koen Aers
 */
@TestForIssue(jiraKey = "HV-2320")
public class MultipleOfConstrainedTest extends AbstractConstrainedTest {

	@Test
	public void nullIsValid() {
		Set<ConstraintViolation<Foo>> violations =
				validator.validate( new Foo( null ) );
		assertNoViolations( violations );
	}

	@Test
	public void multipleIsValid() {
		Set<ConstraintViolation<Foo>> violations =
				validator.validate( new Foo( 9 ) );
		assertNoViolations( violations );
	}

	@Test
	public void zeroIsValid() {
		Set<ConstraintViolation<Foo>> violations =
				validator.validate( new Foo( 0 ) );
		assertNoViolations( violations );
	}

	@Test
	public void nonMultipleIsInvalid() {
		Set<ConstraintViolation<Foo>> violations =
				validator.validate( new Foo( 7 ) );
		assertThat( violations ).containsOnlyViolations(
				violationOf( MultipleOf.class )
		);
	}

	private static class Foo {

		@MultipleOf(3)
		private final Integer value;

		public Foo(Integer value) {
			this.value = value;
		}
	}
}
