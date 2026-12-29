package org.hibernate.validator.internal.constraintvalidators.hv.br;

import jakarta.validation.ConstraintValidatorContext;

import org.hibernate.validator.internal.util.DigitUtil;
import org.hibernate.validator.internal.util.ModUtil;

/**
 * @author Matheus Pereira
 */
final class DFeAccessKeyValidatorSupport {

	private static final int ACCESS_KEY_LENGTH = 44;
	private static final int CHECK_DIGIT_INDEX = ACCESS_KEY_LENGTH - 1;

	private static final int CNPJ_ALPHANUMERIC_START_INDEX = 6;
	private static final int CNPJ_ALPHANUMERIC_END_INDEX = 18;

	private static final int MODEL_START_INDEX = 20;
	private static final int MODEL_END_INDEX = 22;

	private final DFeModel expectedModel;

	DFeAccessKeyValidatorSupport(DFeModel expectedModel) {
		this.expectedModel = expectedModel;
	}

	boolean isValid(CharSequence value, ConstraintValidatorContext context) {
		if ( value == null ) {
			return true;
		}

		if ( value.length() != ACCESS_KEY_LENGTH ) {
			return false;
		}

		if ( !expectedModel.getCode().contentEquals(
				value.subSequence( MODEL_START_INDEX, MODEL_END_INDEX ) ) ) {
			return false;
		}

		int sum = 0;
		for ( int i = 0; i < CHECK_DIGIT_INDEX; i++ ) {
			char character = value.charAt( i );
			int characterValue = DigitUtil.getAsciiDigit( character );
			if ( characterValue < 0 ) {
				if ( i < CNPJ_ALPHANUMERIC_START_INDEX || i >= CNPJ_ALPHANUMERIC_END_INDEX || character < 'A' || character > 'Z' ) {
					return false;
				}
				// Letters are worth their ASCII code minus 48, as in the alphanumeric CNPJ: A=17, B=18, C=19...
				characterValue = character - '0';
			}
			// Weights cycle from two to nine, starting at the character preceding the check digit.
			sum += characterValue * ( 2 + ( CHECK_DIGIT_INDEX - 1 - i ) % 8 );
		}

		return DigitUtil.getAsciiDigit( value.charAt( CHECK_DIGIT_INDEX ) ) == ModUtil.toZeroMappedMod11CheckDigit( ModUtil.calculateMod11Check( sum ) );
	}
}
