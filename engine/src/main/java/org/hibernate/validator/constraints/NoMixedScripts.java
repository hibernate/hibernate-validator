package org.hibernate.validator.constraints;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.CONSTRUCTOR;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.ElementType.TYPE_USE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Documented;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import org.hibernate.validator.Incubating;
import org.hibernate.validator.constraints.NoMixedScripts.List;

/**
 * Validates that the annotated character sequence does not mix characters from different Unicode scripts,
 * e.g. a Cyrillic {@code а} (U+0430) hidden in the otherwise Latin word {@code paypal}.
 * Such mixtures are a common vehicle for homoglyph (look-alike character) spoofing.
 * <p>
 * The check follows the <i>single-script</i> definition of
 * <a href="https://www.unicode.org/reports/tr39/#Mixed_Script_Detection">UTS #39, Unicode Security Mechanisms,
 * section 5.1 "Mixed-Script Detection"</a>:
 * <ul>
 * <li>Characters of the scripts {@link Character.UnicodeScript#COMMON COMMON} and
 * {@link Character.UnicodeScript#INHERITED INHERITED} (digits, punctuation, whitespace, symbols, combining marks,
 * etc.) are compatible with any script and never cause a violation.</li>
 * <li>The combinations of scripts used by the East Asian writing systems are considered a single script:
 * Han with Hiragana and Katakana (Japanese), Han with Hangul (Korean) and Han with Bopomofo.</li>
 * <li>Any other combination of two or more scripts, e.g. Latin with Cyrillic, Latin with Greek or Latin with Han,
 * is considered mixed and therefore invalid.</li>
 * </ul>
 * <p>
 * Limitations:
 * <ul>
 * <li>The script of a character is determined using {@link Character.UnicodeScript#of(int)}, i.e. the Unicode
 * {@code Script} property, and not the {@code Script_Extensions} property referenced by UTS #39, as the latter
 * is not exposed by the JDK. In rare cases this makes the check stricter than UTS #39: a character which has
 * a specific {@code Script} value but is also commonly used with other scripts (e.g. the Arabic-Indic digits
 * used with Thaana) is reported as mixed when combined with these other scripts.</li>
 * <li>The outcome depends on the version of the Unicode Standard supported by the JDK in use. Code points
 * which are not assigned in that version, as well as unpaired surrogates, belong to the script
 * {@link Character.UnicodeScript#UNKNOWN UNKNOWN}, which is treated as a script of its own.</li>
 * <li>Only <i>mixed-script</i> spoofing is detected. A value written entirely in a single script that merely looks
 * like a value in another script (a <i>whole-script confusable</i>, e.g. a word made of Cyrillic letters only that
 * resembles a Latin word) is valid. Invisible characters are not detected either, as they belong to the common
 * scripts.</li>
 * <li>No normalization is applied; the character sequence is validated as is.</li>
 * </ul>
 * <p>
 * The supported type is {@link CharSequence}. {@code null} and empty character sequences are considered valid.
 *
 * @author Andrea Boriero
 * @since 10.0
 */
@Documented
@Constraint(validatedBy = { })
@Target({ METHOD, FIELD, ANNOTATION_TYPE, CONSTRUCTOR, PARAMETER, TYPE_USE })
@Retention(RUNTIME)
@Repeatable(List.class)
@Incubating
public @interface NoMixedScripts {

	String message() default "{org.hibernate.validator.constraints.NoMixedScripts.message}";

	Class<?>[] groups() default { };

	Class<? extends Payload>[] payload() default { };

	/**
	 * Defines several {@code @NoMixedScripts} annotations on the same element.
	 */
	@Target({ METHOD, FIELD, ANNOTATION_TYPE, CONSTRUCTOR, PARAMETER, TYPE_USE })
	@Retention(RUNTIME)
	@Documented
	public @interface List {
		NoMixedScripts[] value();
	}
}
