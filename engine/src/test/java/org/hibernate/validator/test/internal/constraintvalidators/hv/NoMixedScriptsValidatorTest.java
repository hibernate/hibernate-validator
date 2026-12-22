package org.hibernate.validator.test.internal.constraintvalidators.hv;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;

import org.hibernate.validator.constraints.NoMixedScripts;
import org.hibernate.validator.internal.constraintvalidators.hv.NoMixedScriptsValidator;
import org.hibernate.validator.internal.util.annotation.ConstraintAnnotationDescriptor;
import org.hibernate.validator.testutil.MyCustomStringImpl;
import org.hibernate.validator.testutil.TestForIssue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Tests the {@link NoMixedScripts} constraint.
 *
 * @author Andrea Boriero
 */
@TestForIssue(jiraKey = "HV-2335")
public class NoMixedScriptsValidatorTest {

	private NoMixedScriptsValidator validator;

	@BeforeEach
	public void setUp() {
		ConstraintAnnotationDescriptor.Builder<NoMixedScripts> descriptorBuilder =
				new ConstraintAnnotationDescriptor.Builder<>( NoMixedScripts.class );
		validator = new NoMixedScriptsValidator();
		validator.initialize( descriptorBuilder.build().getAnnotation() );
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("singleScriptValues")
	public void singleScriptValuesAreValid(String description, String value) {
		assertTrue( validator.isValid( value, null ) );
	}

	private static Stream<Arguments> singleScriptValues() {
		return Stream.of(
				Arguments.of( "null", null ),
				Arguments.of( "empty", "" ),
				Arguments.of( "blank", "   " ),
				Arguments.of( "Latin", "paypal" ),
				Arguments.of( "Latin with accented letter", "caf\u00E9" ),
				Arguments.of( "Latin with combining mark (Inherited)", "cafe\u0301" ),
				Arguments.of( "Latin with digits, punctuation and whitespace (Common)", "Circ1e, no. 42 - ok!" ),
				Arguments.of( "Latin with emoji (Common)", "hello \uD83D\uDE00" ),
				Arguments.of( "Latin with mathematical sans-serif letters (Common)", "C\uD835\uDDC2\uD835\uDDCB" ),
				Arguments.of( "Common only", "123-456 (789)" ),
				Arguments.of( "Cyrillic", "\u0421\u0456\u0433\u0441\u04C0\u0435" ),
				Arguments.of( "Cyrillic with digits", "\u043F\u0440\u0438\u0432\u0435\u0442 2026" ),
				Arguments.of( "Greek", "\u03A9\u03BC\u03AD\u03B3\u03B1" ),
				Arguments.of( "Arabic", "\u0645\u0631\u062D\u0628\u0627" ),
				Arguments.of( "Supplementary script (Gothic)", "\uD800\uDF30\uD800\uDF31" ),
				Arguments.of( "Han", "\u6771\u4EAC" ),
				Arguments.of( "Han with ideographic closing mark (Common)", "\u3006\u5207" ),
				Arguments.of( "Hiragana with Katakana", "\u306D\u30AC" ),
				Arguments.of( "Han with Hiragana and Katakana", "\u6771\u4EAC\u30BF\u30EF\u30FC\u3078\u884C\u304F" ),
				Arguments.of( "Han with Hangul", "\uD55C\u570B\u8A9E" ),
				Arguments.of( "Han with Bopomofo", "\u4E2D\u3113\u3128\u3125" ),
				Arguments.of( "Unassigned code points only", "\uFFFF\uFFFF" )
		);
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("mixedScriptValues")
	public void mixedScriptValuesAreInvalid(String description, String value) {
		assertFalse( validator.isValid( value, null ) );
	}

	private static Stream<Arguments> mixedScriptValues() {
		return Stream.of(
				Arguments.of( "Latin with Cyrillic a", "p\u0430ypal" ),
				Arguments.of( "Latin with leading Cyrillic", "\u0421ir\u0441l\u0435" ),
				Arguments.of( "Latin with trailing Cyrillic", "paypa\u04C0" ),
				Arguments.of( "Latin with Greek", "\u03A9mega" ),
				Arguments.of( "Cyrillic with Greek", "\u043F\u0440\u03B9\u0432\u0435\u0442" ),
				Arguments.of( "Latin with Cyrillic separated by Common", "abc 123 \u0430\u0431\u0432" ),
				Arguments.of( "Latin with Han", "Tokyo\u6771\u4EAC" ),
				Arguments.of( "Latin with Hiragana", "a\u306D" ),
				Arguments.of( "Latin with Hangul", "a\uD55C" ),
				Arguments.of( "Hiragana with Hangul", "\u306D\uD55C" ),
				Arguments.of( "Katakana with Bopomofo", "\u30AC\u3113" ),
				Arguments.of( "Hangul with Bopomofo", "\uD55C\u3113" ),
				Arguments.of( "Han with Hiragana and Hangul", "\u6771\u306D\uD55C" ),
				Arguments.of( "Han with Hiragana and Latin", "\u6771\u306Da" ),
				Arguments.of( "Latin with supplementary script (Gothic)", "a\uD800\uDF30" ),
				Arguments.of( "Latin with unassigned code point", "a\uFFFF" ),
				Arguments.of( "Latin with unpaired high surrogate", "a\uD800" ),
				Arguments.of( "Latin with unpaired low surrogate", "\uDC00a" )
		);
	}

	@Test
	public void customCharSequenceIsSupported() {
		assertTrue( validator.isValid( new MyCustomStringImpl( "paypal" ), null ) );
		assertFalse( validator.isValid( new MyCustomStringImpl( "p\u0430ypal" ), null ) );
		assertTrue( validator.isValid( new StringBuilder( "\u6771\u4EAC\u30BF\u30EF\u30FC" ), null ) );
	}

	@Test
	public void longValueIsValidatedInASinglePass() {
		String latin = "a".repeat( 1_000_000 );
		assertTrue( validator.isValid( latin, null ) );
		assertFalse( validator.isValid( latin + "\u0430", null ) );
	}
}
