package org.hibernate.validator.test.constraints.annotations.hv;

import static org.hibernate.validator.testutil.ConstraintViolationAssert.assertNoViolations;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.assertThat;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.violationOf;

import java.util.Set;

import jakarta.validation.ConstraintViolation;

import org.hibernate.validator.constraints.SemVer;
import org.hibernate.validator.test.constraints.annotations.AbstractConstrainedTest;
import org.hibernate.validator.testutil.TestForIssue;

import org.junit.jupiter.api.Test;

/**
 * @author Koen Aers
 */
@TestForIssue(jiraKey = "HV-2331")
public class SemVerConstrainedTest extends AbstractConstrainedTest {

	@Test
	public void nullIsValid() {
		Set<ConstraintViolation<Foo>> violations =
				validator.validate( new Foo( null ) );
		assertNoViolations( violations );
	}

	@Test
	public void validSemVerIsValid() {
		Set<ConstraintViolation<Foo>> violations =
				validator.validate( new Foo( "1.0.0" ) );
		assertNoViolations( violations );
	}

	@Test
	public void invalidSemVerIsInvalid() {
		Set<ConstraintViolation<Foo>> violations =
				validator.validate( new Foo( "not.a.version" ) );
		assertThat( violations ).containsOnlyViolations(
				violationOf( SemVer.class )
		);
	}

	private static class Foo {

		@SemVer
		private final String string;

		public Foo(String string) {
			this.string = string;
		}
	}
}
