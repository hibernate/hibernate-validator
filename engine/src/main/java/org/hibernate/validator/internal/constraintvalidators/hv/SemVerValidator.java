package org.hibernate.validator.internal.constraintvalidators.hv;

import java.util.regex.Pattern;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import org.hibernate.validator.constraints.SemVer;

/**
 * Checks that a character sequence is a valid semantic version according to the
 * <a href="https://semver.org">Semantic Versioning 2.0.0</a> specification.
 *
 * @author Koen Aers
 */
public class SemVerValidator implements ConstraintValidator<SemVer, CharSequence> {

	private static final Pattern SEMVER_PATTERN = Pattern.compile(
			"(0|[1-9]\\d*)\\.(0|[1-9]\\d*)\\.(0|[1-9]\\d*)"
					+ "(?:-((?:0|[1-9]\\d*|\\d*[a-zA-Z-][0-9a-zA-Z-]*)(?:\\.(?:0|[1-9]\\d*|\\d*[a-zA-Z-][0-9a-zA-Z-]*))*))?"
					+ "(?:\\+([0-9a-zA-Z-]+(?:\\.[0-9a-zA-Z-]+)*))?"
	);

	@Override
	public boolean isValid(CharSequence value, ConstraintValidatorContext context) {
		if ( value == null ) {
			return true;
		}
		return SEMVER_PATTERN.matcher( value ).matches();
	}
}
