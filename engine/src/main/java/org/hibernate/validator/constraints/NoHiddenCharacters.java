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
import org.hibernate.validator.constraints.NoHiddenCharacters.List;

/**
 * The annotated character sequence must not contain hidden characters, i.e. characters that are not visible
 * to the person reading, typing or copying the text.
 * <p>
 * This can be used to detect text carrying invisible content, e.g. instructions encoded with invisible characters.
 * <p>
 * The rejected characters depend on the configured {@link #level()}:
 * <ul>
 *     <li>{@link Level#STRICT} (default): rejects characters of type {@link Character#CONTROL},
 *     {@link Character#FORMAT} and {@link Character#PRIVATE_USE}, plus a fixed list of other invisible characters.</li>
 *     <li>{@link Level#STANDARD}: only rejects characters of type {@link Character#CONTROL}. Most hidden characters,
 *     such as zero-width characters, are <strong>not</strong> detected at this level.</li>
 * </ul>
 * Tabs and line breaks ({@code \t}, {@code \n} and {@code \r}) are accepted at both levels.
 * <p>
 * Character types are determined with {@link Character#getType(int)}, and therefore depend on the version of Unicode
 * supported by the JDK in use. As a consequence, {@link Level#STRICT} may produce different results for the same text
 * on different JDK versions, e.g. for format characters added in a more recent version of Unicode.
 * {@link Level#STANDARD} is not affected, as the set of control characters is fixed.
 * <p>
 * Note that {@link Level#STRICT} also rejects some legitimate text relying on invisible characters:
 * many emoji, which contain a variation selector (U+FE0F) or a zero-width joiner (U+200D), and text in scripts using
 * the zero-width joiner or non-joiner (U+200C), e.g. Persian or Indic scripts.
 * It also rejects the few format characters that are visible, e.g. the Arabic number sign (U+0600)
 * and the Arabic end of ayah (U+06DD).
 * Use {@link Level#STANDARD} if such text must be accepted.
 * <p>
 * This constraint is meant to be combined with other constraints on text:
 * <ul>
 *     <li>{@link Trimmed} to reject leading and trailing whitespace, including tabs and line breaks;</li>
 *     <li>{@link Encoding} to reject characters that cannot be encoded in a given charset; with any charset,
 *     e.g. {@code UTF-8}, it rejects unpaired surrogates, which are accepted by this constraint;</li>
 *     <li>{@link Normalized} to require a Unicode normalization form.</li>
 * </ul>
 * <p>
 * This constraint only inspects the characters of the sequence. In particular, it cannot detect:
 * <ul>
 *     <li>whether the text was typed or pasted;</li>
 *     <li>text that was hidden by its styling before being copied, e.g. white text on a white background;</li>
 *     <li>unusual space characters, e.g. the no-break space (U+00A0), which are accepted at all levels;</li>
 *     <li>characters that are not displayed because the font in use does not support them.</li>
 * </ul>
 * <p>
 * The supported type is {@code CharSequence}. {@code null} values and empty character sequences are considered valid.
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
public @interface NoHiddenCharacters {

	String message() default "{org.hibernate.validator.constraints.NoHiddenCharacters.message}";

	Class<?>[] groups() default { };

	Class<? extends Payload>[] payload() default { };

	/**
	 * @return the level determining which character categories are rejected
	 */
	Level level() default Level.STRICT;

	/**
	 * Defines which characters are considered hidden.
	 */
	enum Level {
		/**
		 * Rejects characters of type {@link Character#CONTROL}, i.e. of the Unicode general category control
		 * ({@code Cc}), except {@code \t}, {@code \n} and {@code \r}. Other invisible characters, such as zero-width
		 * characters, are accepted.
		 * <p>
		 * The set of control characters is fixed, so the result does not depend on the JDK version.
		 */
		STANDARD,
		/**
		 * Rejects everything rejected by {@link #STANDARD}, plus:
		 * <ul>
		 *     <li>characters of type {@link Character#FORMAT}, i.e. format characters ({@code Cf}), e.g. zero-width
		 *     characters, bidirectional control characters, the byte order mark, the soft hyphen and tag characters;</li>
		 *     <li>characters of type {@link Character#PRIVATE_USE}, i.e. private use characters ({@code Co});</li>
		 *     <li>all other characters having the Unicode property {@code Default_Ignorable_Code_Point},
		 *     e.g. variation selectors and Hangul fillers;</li>
		 *     <li>the line separator (U+2028) and the paragraph separator (U+2029);</li>
		 *     <li>the Braille pattern blank (U+2800) and the musical symbol null notehead (U+1D159),
		 *     which are rendered as blanks.</li>
		 * </ul>
		 * The format characters are those known to the JDK in use, see {@link Character#getType(int)}:
		 * a character added as a format character in a recent version of Unicode is only rejected on a JDK
		 * supporting that version. The other characters listed above do not depend on the JDK version.
		 */
		STRICT
	}

	/**
	 * Defines several {@code @NoHiddenCharacters} annotations on the same element.
	 */
	@Target({ METHOD, FIELD, ANNOTATION_TYPE, CONSTRUCTOR, PARAMETER, TYPE_USE })
	@Retention(RUNTIME)
	@Documented
	public @interface List {
		NoHiddenCharacters[] value();
	}
}
