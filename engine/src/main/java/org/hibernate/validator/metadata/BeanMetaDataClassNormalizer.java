package org.hibernate.validator.metadata;

import jakarta.validation.ValidatorFactory;

import org.hibernate.validator.Incubating;

/**
 * Defines how the validated class is normalized before being used as the key to get the bean metadata.
 * <p>
 * In the case of the predefined scope validator factory, we have to register all the classes that will ever be
 * validated. To validate method calls, frameworks usually generate proxies to intercept the calls. Such proxies might
 * be hard to register in the predefined scope validator factory as they are generated code.
 * <p>
 * This contract allows to normalize the class before obtaining the metadata from the
 * {@code PredefinedScopeBeanMetaDataManager} so that we only have to register the original bean class and not the proxy
 * class.
 * <p>
 * Apart from avoiding the need to register the class, it also avoids generating unnecessary metadata for the proxy
 * classes.
 *
 * @author Guillaume Smet
 * @since 6.1
 */
@Incubating
public interface BeanMetaDataClassNormalizer {

	/**
	 * Returns the class used as the metadata key for {@code beanClass}.
	 * For the lifetime of a {@link ValidatorFactory}, the same input class must always yield
	 * the same {@link Class} object. Hibernate Validator may reuse this result across validations.
	 * <p>
	 * Normalization must also be idempotent. If {@code normalize(beanClass)} returns {@code target},
	 * then {@code normalize(target) == target}. For example, a proxy normalizer must unwrap all
	 * applicable proxy layers in one call.
	 *
	 * @param <T> the type of the original bean
	 * @param beanClass the original bean class
	 * @return the normalized class
	 */
	<T> Class<? super T> normalize(Class<T> beanClass);
}
