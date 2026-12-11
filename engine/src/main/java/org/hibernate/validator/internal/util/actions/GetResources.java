

package org.hibernate.validator.internal.util.actions;

import java.io.IOException;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;

/**
 * Looks up resources in a class loader.
 *
 * @author Hardy Ferentschik
 */
public final class GetResources {

	private GetResources() {
	}

	public static Enumeration<URL> action(ClassLoader classLoader, String resourceName) {
		try {
			return classLoader.getResources( resourceName );
		}
		catch (IOException e) {
			// Collections.emptyEnumeration() would be 1.7
			return Collections.enumeration( Collections.<URL>emptyList() );
		}
	}
}
