package org.hibernate.validator.spi.properties;

import java.util.List;
import java.util.Optional;

import jakarta.validation.ValidatorFactory;

import org.hibernate.validator.Incubating;

/**
 * Used to define the strategy to detect the getters of a bean.
 * <p>
 * A getter is considered as being a property of the bean and thus validated when validating the bean.
 * <p>
 * For the lifetime of a {@link ValidatorFactory}, a strategy must consistently return the same
 * optional property name for a given executable and the same ordered candidate names for a given
 * property name. Implementations may cache these results.
 *
 * @author Marko Bekhta
 * @since 6.1.0
 */
@Incubating
public interface GetterPropertySelectionStrategy {

	/**
	 * Returns the property corresponding to the getter if the method is considered a getter.
	 *
	 * @param executable a {@link ConstrainableExecutable}
	 *
	 * @return an optional containing the property corresponding to the given executable if it is considered a getter,
	 * or an empty optional otherwise
	 *
	 * @throws IllegalArgumentException if a property name cannot be constructed
	 */
	Optional<String> getProperty(ConstrainableExecutable executable);

	/**
	 * Gives the ordered list of possible method names based on a property name. Usually, it means
	 * a property name prefixed with something like "get", "is", "has" etc.
	 *
	 * @param propertyName a property name
	 *
	 * @return the ordered list of possible getter names
	 */
	List<String> getGetterMethodNameCandidates(String propertyName);

}
