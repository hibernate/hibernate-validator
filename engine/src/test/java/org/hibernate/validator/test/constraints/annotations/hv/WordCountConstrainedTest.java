package org.hibernate.validator.test.constraints.annotations.hv;

import static org.hibernate.validator.testutil.ConstraintViolationAssert.assertNoViolations;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.assertThat;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.violationOf;

import java.util.Set;

import jakarta.validation.ConstraintViolation;

import org.hibernate.validator.constraints.WordCount;
import org.hibernate.validator.test.constraints.annotations.AbstractConstrainedTest;
import org.hibernate.validator.testutil.TestForIssue;

import org.junit.jupiter.api.Test;

/**
 * @author Koen Aers
 */
@TestForIssue(jiraKey = "HV-2323")
public class WordCountConstrainedTest extends AbstractConstrainedTest {

	@Test
	public void nullIsValid() {
		Set<ConstraintViolation<Foo>> violations =
				validator.validate( new Foo( null ) );
		assertNoViolations( violations );
	}

	@Test
	public void validWordCount() {
		Set<ConstraintViolation<Foo>> violations =
				validator.validate( new Foo( "one two three" ) );
		assertNoViolations( violations );
	}

	@Test
	public void tooFewWords() {
		Set<ConstraintViolation<Foo>> violations =
				validator.validate( new Foo( "single" ) );
		assertThat( violations ).containsOnlyViolations(
				violationOf( WordCount.class )
		);
	}

	@Test
	public void tooManyWords() {
		Set<ConstraintViolation<Foo>> violations =
				validator.validate( new Foo( "one two three four five six" ) );
		assertThat( violations ).containsOnlyViolations(
				violationOf( WordCount.class )
		);
	}

	private static class Foo {

		@WordCount(min = 2, max = 5)
		private final String text;

		public Foo(String text) {
			this.text = text;
		}
	}
}
