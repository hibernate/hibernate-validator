package org.hibernate.validator.internal.constraintvalidators.hv;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import org.hibernate.validator.constraints.NoHiddenCharacters;

/**
 * Checks that a character sequence does not contain hidden characters,
 * according to the configured {@link NoHiddenCharacters.Level}.
 *
 * @author Andrea Boriero
 * @since 10.0
 */
public class NoHiddenCharactersValidator implements ConstraintValidator<NoHiddenCharacters, CharSequence> {

	private boolean strict;

	@Override
	public void initialize(NoHiddenCharacters constraintAnnotation) {
		this.strict = constraintAnnotation.level() == NoHiddenCharacters.Level.STRICT;
	}

	@Override
	public boolean isValid(CharSequence value, ConstraintValidatorContext constraintValidatorContext) {
		if ( value == null ) {
			return true;
		}

		int length = value.length();
		int i = 0;
		while ( i < length ) {
			// Iterate over code points rather than chars so supplementary characters (e.g. supplementary
			// private use planes) are classified correctly. Unpaired surrogates are deliberately accepted:
			// rejecting them is the responsibility of @Encoding.
			int codePoint = Character.codePointAt( value, i );
			switch ( Character.getType( codePoint ) ) {
				case Character.CONTROL:
					if ( !isTabOrLineBreak( codePoint ) ) {
						return false;
					}
					break;
				case Character.FORMAT:
				case Character.PRIVATE_USE:
					if ( strict ) {
						return false;
					}
					break;
				default:
					if ( strict && isHidden( codePoint ) ) {
						return false;
					}
					break;
			}
			i += Character.charCount( codePoint );
		}
		return true;
	}

	private static boolean isTabOrLineBreak(int codePoint) {
		return codePoint == '\t' || codePoint == '\n' || codePoint == '\r';
	}

	/**
	 * Detects the invisible characters that cannot be identified by their general category alone: the code points having
	 * the Unicode property {@code Default_Ignorable_Code_Point} which are not format characters ({@code Cf}),
	 * plus the line and paragraph separators and a few characters that are rendered as blanks without being spaces.
	 * <p>
	 * The JDK does not expose {@code Default_Ignorable_Code_Point}, hence the hard-coded ranges.
	 */
	private static boolean isHidden(int codePoint) {
		// fast path: there are no such characters before the combining grapheme joiner
		if ( codePoint < 0x034F ) {
			return false;
		}
		return codePoint == 0x034F // combining grapheme joiner
				|| codePoint == 0x115F || codePoint == 0x1160 // Hangul choseong and jungseong fillers
				|| codePoint == 0x17B4 || codePoint == 0x17B5 // Khmer inherent vowels
				|| codePoint >= 0x180B && codePoint <= 0x180F // Mongolian variation selectors and vowel separator
				|| codePoint == 0x2028 || codePoint == 0x2029 // line and paragraph separators
				|| codePoint == 0x2065 // unassigned, default ignorable
				|| codePoint == 0x2800 // Braille pattern blank
				|| codePoint == 0x3164 || codePoint == 0xFFA0 // Hangul filler and halfwidth Hangul filler
				|| codePoint >= 0xFE00 && codePoint <= 0xFE0F // variation selectors
				|| codePoint >= 0xFFF0 && codePoint <= 0xFFF8 // unassigned, default ignorable
				|| codePoint == 0x1D159 // musical symbol null notehead
				|| codePoint >= 0xE0000 && codePoint <= 0xE0FFF; // tags, supplementary variation selectors, unassigned
	}
}
