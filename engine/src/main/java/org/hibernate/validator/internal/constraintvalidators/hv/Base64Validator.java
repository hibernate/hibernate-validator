package org.hibernate.validator.internal.constraintvalidators.hv;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import org.hibernate.validator.constraints.Base64;

/**
 * Checks that the character sequence is a valid Base64 encoded string, using either the basic or the
 * URL and Filename safe alphabet of RFC 4648.
 * <p>
 * The value is checked in a single pass over its characters; it is neither copied nor decoded.
 *
 * @author Andrea Boriero
 */
public class Base64Validator implements ConstraintValidator<Base64, CharSequence> {

	private static final char PADDING = '=';

	private char char62;
	private char char63;

	@Override
	public void initialize(Base64 constraintAnnotation) {
		if ( constraintAnnotation.urlSafe() ) {
			char62 = '-';
			char63 = '_';
		}
		else {
			char62 = '+';
			char63 = '/';
		}
	}

	@Override
	public boolean isValid(CharSequence value, ConstraintValidatorContext constraintValidatorContext) {
		if ( value == null ) {
			return true;
		}

		int length = value.length();
		int dataLength = 0;
		// Count the leading characters belonging to the selected alphabet. The scan stops at the first
		// character outside of it, which is either the start of the padding or an illegal character:
		// this is not decided here but by the checks below, which require whatever follows the data
		// characters to be exactly the expected padding.
		while ( dataLength < length && isAlphabetCharacter( value.charAt( dataLength ) ) ) {
			dataLength++;
		}

		// number of characters in the final, possibly incomplete, unit of 4 characters
		int finalUnitLength = dataLength % 4;

		if ( dataLength == length ) {
			// no padding: only a dangling single character cannot be decoded
			return finalUnitLength != 1;
		}

		// anything after the data characters must be exactly the padding completing the final unit
		int expectedPaddingLength;
		if ( finalUnitLength == 2 ) {
			expectedPaddingLength = 2;
		}
		else if ( finalUnitLength == 3 ) {
			expectedPaddingLength = 1;
		}
		else {
			return false;
		}

		if ( length - dataLength != expectedPaddingLength ) {
			return false;
		}
		for ( int i = dataLength; i < length; i++ ) {
			if ( value.charAt( i ) != PADDING ) {
				return false;
			}
		}
		return true;
	}

	private boolean isAlphabetCharacter(char c) {
		return c >= 'A' && c <= 'Z'
				|| c >= 'a' && c <= 'z'
				|| c >= '0' && c <= '9'
				|| c == char62
				|| c == char63;
	}
}
