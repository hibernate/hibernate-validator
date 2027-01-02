package org.hibernate.validator.test.internal.constraintvalidators.hv;

import static java.lang.Character.UnicodeScript.COMMON;
import static java.lang.Character.UnicodeScript.CYRILLIC;
import static java.lang.Character.UnicodeScript.GOTHIC;
import static java.lang.Character.UnicodeScript.HAN;
import static java.lang.Character.UnicodeScript.HIRAGANA;
import static java.lang.Character.UnicodeScript.KATAKANA;
import static java.lang.Character.UnicodeScript.LATIN;
import static java.lang.Character.UnicodeScript.UNKNOWN;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.hibernate.validator.constraints.UnicodeScript;
import org.hibernate.validator.internal.constraintvalidators.hv.UnicodeScriptValidator;
import org.hibernate.validator.internal.util.annotation.ConstraintAnnotationDescriptor;
import org.hibernate.validator.testutil.TestForIssue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests the {@link UnicodeScript} constraint.
 *
 * @author Andrea Boriero
 * @since 10.0
 */
@TestForIssue(jiraKey = "HV-2333")
public class UnicodeScriptValidatorTest {

	private UnicodeScriptValidator validator;

	@BeforeEach
	public void setUp() {
		validator = new UnicodeScriptValidator();
	}

	private void initialize(Character.UnicodeScript... scripts) {
		ConstraintAnnotationDescriptor.Builder<UnicodeScript> descriptorBuilder =
				new ConstraintAnnotationDescriptor.Builder<>( UnicodeScript.class );
		descriptorBuilder.setAttribute( "value", scripts );
		validator.initialize( descriptorBuilder.build().getAnnotation() );
	}

	@Test
	public void allowsNullAndEmpty() {
		initialize( LATIN );
		assertTrue( validator.isValid( null, null ) );
		assertTrue( validator.isValid( "", null ) );
		assertTrue( validator.isValid( new StringBuilder(), null ) );
	}

	@Test
	public void singleScript() {
		initialize( LATIN );
		assertTrue( validator.isValid( "Anna", null ) );
		assertTrue( validator.isValid( "Jos\u00E9 2", null ) );
		assertTrue( validator.isValid( new StringBuilder( "Anna" ), null ) );

		// Cyrillic word
		assertFalse( validator.isValid( "\u0410\u043D\u043D\u0430", null ) );
		// a single Cyrillic letter at the beginning, in the middle and at the end
		assertFalse( validator.isValid( "\u0410nna", null ) );
		assertFalse( validator.isValid( "p\u0430ypal", null ) );
		assertFalse( validator.isValid( "Ann\u0430", null ) );
		assertFalse( validator.isValid( new StringBuilder( "Ann\u0430" ), null ) );
	}

	@Test
	public void multipleScripts() {
		initialize( LATIN, CYRILLIC );
		assertTrue( validator.isValid( "Anna", null ) );
		assertTrue( validator.isValid( "\u0410\u043D\u043D\u0430", null ) );
		// the specified scripts can be mixed
		assertTrue( validator.isValid( "p\u0430ypal", null ) );
		// Greek
		assertFalse( validator.isValid( "\u03B1", null ) );
	}

	@Test
	public void japanese() {
		// Han, Hiragana and Katakana
		String value = "\u6F22\u3072\u30AB";
		initialize( HAN, HIRAGANA, KATAKANA );
		assertTrue( validator.isValid( value, null ) );
		initialize( HAN );
		assertFalse( validator.isValid( value, null ) );
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"123",
			" \t\n!?.,-",
			// euro sign
			"\u20AC",
			// emoji, outside of the BMP
			"\uD83D\uDE00",
			// zero-width space and right-to-left override
			"\u200B\u202E"
	})
	public void commonIsAlwaysAllowed(String value) {
		initialize( LATIN );
		assertTrue( validator.isValid( value, null ) );
		initialize( CYRILLIC );
		assertTrue( validator.isValid( value, null ) );
	}

	@Test
	public void inheritedIsAlwaysAllowed() {
		initialize( LATIN );
		// "e" followed by a combining acute accent
		assertTrue( validator.isValid( "e\u0301", null ) );
		// the base character is still checked
		assertFalse( validator.isValid( "\u0438\u0301", null ) );
	}

	@Test
	public void commonOnly() {
		initialize( COMMON );
		assertTrue( validator.isValid( "123", null ) );
		assertTrue( validator.isValid( "1\u0301", null ) );
		assertFalse( validator.isValid( "Anna", null ) );
	}

	@Test
	public void supplementaryCharacters() {
		// Gothic letter ahsa
		String value = "\uD800\uDF30";
		initialize( GOTHIC );
		assertTrue( validator.isValid( value, null ) );
		initialize( LATIN );
		assertFalse( validator.isValid( value, null ) );
		assertFalse( validator.isValid( "a" + value, null ) );
	}

	@Test
	public void unknownIsRejectedUnlessSpecified() {
		// built programmatically, as unpaired surrogates cannot be reliably stored in annotation attributes
		String[] values = {
				// unpaired high and low surrogates
				"a\uD83D",
				"\uD83Da",
				"\uDE00",
				// private use
				"\uE000",
				// noncharacter, never assigned
				"\uFFFF"
		};
		for ( String value : values ) {
			initialize( LATIN );
			assertFalse( validator.isValid( value, null ) );
			initialize( LATIN, UNKNOWN );
			assertTrue( validator.isValid( value, null ) );
		}
	}

	@Test
	public void emptyScriptsThrows() {
		assertThatThrownBy( () -> initialize() )
				.isInstanceOf( IllegalArgumentException.class )
				.hasMessageContaining( "value" );
	}
}
