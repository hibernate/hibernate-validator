package org.hibernate.validator.internal.constraintvalidators.hv;

import static org.hibernate.validator.internal.util.logging.Messages.MESSAGES;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import org.hibernate.validator.constraints.UnicodeScript;
import org.hibernate.validator.internal.util.Contracts;

/**
 * Checks that every character of a given character sequence (e.g. string) belongs to one of the allowed Unicode scripts.
 *
 * @author Andrea Boriero
 * @since 10.0
 */
public class UnicodeScriptValidator implements ConstraintValidator<UnicodeScript, CharSequence> {

	private Set<Character.UnicodeScript> allowedScripts;

	@Override
	public void initialize(UnicodeScript constraintAnnotation) {
		Character.UnicodeScript[] scripts = constraintAnnotation.value();
		// Without any script, only the shared characters would be accepted, which is most likely a mistake.
		Contracts.assertNotEmpty( scripts, MESSAGES.parameterMustNotBeEmpty( "value" ) );

		// COMMON and INHERITED characters are used with several scripts, so they cannot be attributed to a disallowed one.
		allowedScripts = EnumSet.of( Character.UnicodeScript.COMMON, Character.UnicodeScript.INHERITED );
		allowedScripts.addAll( Arrays.asList( scripts ) );
	}

	@Override
	public boolean isValid(CharSequence value, ConstraintValidatorContext constraintValidatorContext) {
		if ( value == null ) {
			return true;
		}

		// Iterate over code points rather than chars, as supplementary characters are made of two surrogates.
		int length = value.length();
		int index = 0;
		while ( index < length ) {
			int codePoint = Character.codePointAt( value, index );
			if ( !allowedScripts.contains( Character.UnicodeScript.of( codePoint ) ) ) {
				return false;
			}
			index += Character.charCount( codePoint );
		}
		return true;
	}
}
