package org.hibernate.validator.test.constraints.annotations.hv;

import static org.hibernate.validator.testutil.ConstraintViolationAssert.assertNoViolations;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.assertThat;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.violationOf;

import java.util.List;
import java.util.Set;

import jakarta.validation.ConstraintViolation;

import org.hibernate.validator.constraints.Encoding;
import org.hibernate.validator.constraints.NoHiddenCharacters;
import org.hibernate.validator.constraints.Trimmed;
import org.hibernate.validator.test.constraints.annotations.AbstractConstrainedTest;
import org.hibernate.validator.testutil.TestForIssue;

import org.junit.jupiter.api.Test;

/**
 * @author Andrea Boriero
 * @since 10.0
 */
@TestForIssue(jiraKey = "HV-2294")
public class NoHiddenCharactersConstrainedTest extends AbstractConstrainedTest {

	@Test
	public void testNoHiddenCharactersValid() {
		Foo foo = new Foo( "foobar", "foobar" );
		Set<ConstraintViolation<Foo>> violations = validator.validate( foo );
		assertNoViolations( violations );
	}

	@Test
	public void testNoHiddenCharactersNullValid() {
		Foo foo = new Foo( null, null );
		Set<ConstraintViolation<Foo>> violations = validator.validate( foo );
		assertNoViolations( violations );
	}

	@Test
	public void testControlCharacterInvalidAtBothLevels() {
		Foo foo = new Foo( "foo\u0000bar", "foo\u0000bar" );
		Set<ConstraintViolation<Foo>> violations = validator.validate( foo );
		assertThat( violations ).containsOnlyViolations(
				violationOf( NoHiddenCharacters.class ).withProperty( "standard" ),
				violationOf( NoHiddenCharacters.class ).withProperty( "strict" )
		);
	}

	@Test
	public void testZeroWidthCharacterInvalidOnlyWhenStrict() {
		Foo foo = new Foo( "foo\u200Bbar", "foo\u200Bbar" );
		Set<ConstraintViolation<Foo>> violations = validator.validate( foo );
		assertThat( violations ).containsOnlyViolations(
				violationOf( NoHiddenCharacters.class ).withProperty( "strict" )
		);
	}

	@Test
	public void testTabsAndLineBreaksValidAtBothLevels() {
		Foo foo = new Foo( "foo\n\tbar\r\n", "foo\n\tbar\r\n" );
		Set<ConstraintViolation<Foo>> violations = validator.validate( foo );
		assertNoViolations( violations );
	}

	@Test
	public void testComposition() {
		assertNoViolations( validator.validate( new Composed( "foo\nbar" ) ) );
		assertThat( validator.validate( new Composed( "foo\u200Bbar" ) ) ).containsOnlyViolations(
				violationOf( NoHiddenCharacters.class )
		);
		// Each of these is the responsibility of exactly one of the other constraints
		assertThat( validator.validate( new Composed( "foobar\n" ) ) ).containsOnlyViolations(
				violationOf( Trimmed.class )
		);
		assertThat( validator.validate( new Composed( "foo\uD800bar" ) ) ).containsOnlyViolations(
				violationOf( Encoding.class )
		);
	}

	@Test
	public void testTypeUseValid() {
		Bar bar = new Bar( List.of( "foo", "bar" ) );
		Set<ConstraintViolation<Bar>> violations = validator.validate( bar );
		assertNoViolations( violations );
	}

	@Test
	public void testTypeUseInvalid() {
		Bar bar = new Bar( List.of( "foo", "b\u0000r" ) );
		Set<ConstraintViolation<Bar>> violations = validator.validate( bar );
		assertThat( violations ).containsOnlyViolations(
				violationOf( NoHiddenCharacters.class )
		);
	}

	private static class Foo {

		@NoHiddenCharacters(level = NoHiddenCharacters.Level.STANDARD)
		private final String standard;

		@NoHiddenCharacters
		private final String strict;

		public Foo(String standard, String strict) {
			this.standard = standard;
			this.strict = strict;
		}
	}

	private static class Composed {

		@NoHiddenCharacters
		@Trimmed
		@Encoding(charset = "UTF-8")
		private final String value;

		public Composed(String value) {
			this.value = value;
		}
	}

	private static class Bar {

		private final List<@NoHiddenCharacters String> values;

		public Bar(List<String> values) {
			this.values = values;
		}
	}
}
