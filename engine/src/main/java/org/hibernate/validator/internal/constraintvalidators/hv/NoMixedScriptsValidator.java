package org.hibernate.validator.internal.constraintvalidators.hv;

import java.lang.Character.UnicodeScript;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import org.hibernate.validator.constraints.NoMixedScripts;

/**
 * Checks that a character sequence is single-script as defined by UTS #39, section 5.1 "Mixed-Script Detection",
 * using the {@code Script} property exposed by {@link UnicodeScript#of(int)}.
 *
 * @author Andrea Boriero
 * @since 10.0
 */
public class NoMixedScriptsValidator implements ConstraintValidator<NoMixedScripts, CharSequence> {

	// The writing systems made of several scripts that UTS #39 adds to the script set of a character.
	// Hntl (Traditional Han with Latin) is intentionally left out so that Latin mixed with Han is rejected.
	private static final int JAPANESE = 1;
	private static final int KOREAN = 1 << 1;
	private static final int HAN_WITH_BOPOMOFO = 1 << 2;
	private static final int ALL_WRITING_SYSTEMS = JAPANESE | KOREAN | HAN_WITH_BOPOMOFO;

	@Override
	public boolean isValid(CharSequence value, ConstraintValidatorContext context) {
		if ( value == null ) {
			return true;
		}

		// The resolved script set of UTS #39 is the intersection of the script sets of all the characters.
		// As a character contributes its own script plus, at most, a few of the writing systems above,
		// that intersection is non-empty if and only if all the characters share the very same script
		// or at least one writing system is common to all of them.
		UnicodeScript firstScript = null;
		boolean sameScript = true;
		// Bit mask of the multi-script writing systems that are still compatible with every character seen so far.
		// It starts with all of them and each character clears the ones its script does not belong to:
		// e.g. Han keeps them all, Hiragana keeps only JAPANESE, Latin clears them all.
		// Once it reaches 0, the value can only be valid if all its characters share the very same script.
		int writingSystems = ALL_WRITING_SYSTEMS;

		int length = value.length();
		int codePoint;
		for ( int i = 0; i < length; i += Character.charCount( codePoint ) ) {
			codePoint = Character.codePointAt( value, i );
			UnicodeScript script = UnicodeScript.of( codePoint );

			// these are compatible with any script
			if ( script == UnicodeScript.COMMON || script == UnicodeScript.INHERITED ) {
				continue;
			}

			if ( firstScript == null ) {
				firstScript = script;
			}
			else if ( script != firstScript ) {
				sameScript = false;
			}
			writingSystems &= writingSystemsOf( script );

			// Different scripts alone are not enough to reject the value: regular East Asian text
			// legitimately combines several of them, e.g. Japanese uses Han, Hiragana and Katakana together.
			// The value is mixed only if, in addition, no writing system contains all the scripts seen so far:
			//   Latin + Latin        -> same script, no writing system      -> valid
			//   Han + Katakana       -> different scripts, JAPANESE left    -> valid
			//   Hiragana + Hangul    -> different scripts, nothing left     -> invalid
			//   Latin + Cyrillic     -> different scripts, nothing left     -> invalid
			//   Latin + Han          -> different scripts, nothing left     -> invalid
			if ( !sameScript && writingSystems == 0 ) {
				return false;
			}
		}

		return true;
	}

	/**
	 * Returns the bit mask of the multi-script writing systems the given script is part of,
	 * or {@code 0} if it is not part of any of them.
	 */
	private static int writingSystemsOf(UnicodeScript script) {
		switch ( script ) {
			case HAN:
				return ALL_WRITING_SYSTEMS;
			case HIRAGANA:
			case KATAKANA:
				return JAPANESE;
			case HANGUL:
				return KOREAN;
			case BOPOMOFO:
				return HAN_WITH_BOPOMOFO;
			default:
				return 0;
		}
	}
}
