package org.hibernate.validator.internal.metadata.aggregated;

import static org.hibernate.validator.internal.util.CollectionHelper.newHashMap;
import static org.hibernate.validator.internal.util.CollectionHelper.newHashSet;

import java.lang.invoke.MethodHandles;
import java.lang.reflect.Executable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.validation.ElementKind;
import jakarta.validation.groups.Default;
import jakarta.validation.metadata.BeanDescriptor;
import jakarta.validation.metadata.ConstructorDescriptor;
import jakarta.validation.metadata.PropertyDescriptor;

import org.hibernate.validator.internal.engine.groups.Group;
import org.hibernate.validator.internal.engine.groups.Sequence;
import org.hibernate.validator.internal.engine.groups.ValidationOrderGenerator;
import org.hibernate.validator.internal.engine.tracking.ProcessedBeansTrackingStrategy;
import org.hibernate.validator.internal.metadata.core.MetaConstraint;
import org.hibernate.validator.internal.metadata.descriptor.BeanDescriptorImpl;
import org.hibernate.validator.internal.metadata.descriptor.ConstraintDescriptorImpl;
import org.hibernate.validator.internal.metadata.descriptor.ExecutableDescriptorImpl;
import org.hibernate.validator.internal.metadata.facets.Cascadable;
import org.hibernate.validator.internal.properties.Signature;
import org.hibernate.validator.internal.util.CollectionHelper;
import org.hibernate.validator.internal.util.ExecutableHelper;
import org.hibernate.validator.internal.util.classhierarchy.ClassHierarchyHelper;
import org.hibernate.validator.internal.util.classhierarchy.Filters;
import org.hibernate.validator.internal.util.logging.Log;
import org.hibernate.validator.internal.util.logging.LoggerFactory;
import org.hibernate.validator.internal.util.stereotypes.Immutable;
import org.hibernate.validator.spi.group.DefaultGroupSequenceProvider;
import org.hibernate.validator.spi.tracking.ProcessedBeansTrackingVoter;
import org.hibernate.validator.spi.tracking.ProcessedBeansTrackingVoter.Vote;

/**
 * This class encapsulates all meta data needed for validation. Implementations of {@code Validator} interface can
 * instantiate an instance of this class and delegate the metadata extraction to it.
 *
 * @author Hardy Ferentschik
 * @author Gunnar Morling
 * @author Kevin Pollet &lt;kevin.pollet@serli.com&gt; (C) 2011 SERLI
 * @author Chris Beckey &lt;cbeckey@paypal.com&gt;
 * @author Guillaume Smet
 * @author Marko Bekhta
 */
public final class BeanMetaDataImpl<T> implements BeanMetaData<T> {

	private static final Log LOG = LoggerFactory.make( MethodHandles.lookup() );

	/**
	 * Represents the "sequence" of just Default.class.
	 */
	private static final List<Class<?>> DEFAULT_GROUP_SEQUENCE = Collections.<Class<?>>singletonList( Default.class );

	/**
	 * Whether there are any constraints or cascades at all.
	 */
	private final boolean hasConstraints;

	private final ValidationOrderGenerator validationOrderGenerator;

	/**
	 * The root bean class for this meta data.
	 */
	private final Class<T> beanClass;

	/**
	 * Indexed list of all class level constraints for this bean type (defined on any implemented interfaces or super types)
	 */
	@Immutable
	private final List<MetaConstraint<?>> classMetaConstraints;

	/**
	 * Indexed list of all property level constraints for this bean type (defined on any implemented interfaces or super types)
	 */
	@Immutable
	private final List<MetaConstraint<?>> propertyMetaConstraints;

	/**
	 * Combination of class and property level constraints for this bean type (defined on any implemented interfaces or super types)
	 */
	@Immutable
	private final List<MetaConstraint<?>> allMetaConstraints;

	/**
	 * Indexed list of all class level constraints which are directly defined on the bean or any of the directly implemented interfaces
	 */
	@Immutable
	private final List<MetaConstraint<?>> directClassMetaConstraints;

	/**
	 * Indexed list of all property level constraints which are directly defined on the bean or any of the directly implemented interfaces
	 */
	@Immutable
	private final List<MetaConstraint<?>> directPropertyMetaConstraints;

	/**
	 * Indexed list of all constraints which are directly defined on the bean or any of the directly implemented interfaces
	 */
	@Immutable
	private final List<MetaConstraint<?>> allDirectMetaConstraints;

	/**
	 * Contains constrained related meta data for all the constrained methods and constructors of the type represented
	 * by this bean meta data. Keyed by executable, values are an aggregated view on each executable together with all
	 * the executables from the inheritance hierarchy with the same signature.
	 * <p>
	 * An entry will be stored once under the signature of the represented method and all the methods it overrides
	 * (there will only be more than one entry in case of generics in the parameters, e.g. in case of a super-type
	 * method {@code foo(T)} and an overriding sub-type method {@code foo(String)} two entries for the same executable
	 * meta-data will be stored).
	 */
	@Immutable
	private final Map<Signature, ExecutableMetaData> executableMetaDataMap;

	/**
	 * The set of unconstrained executables of the bean. It contains all the relevant signatures, following the same
	 * rules as {@code executableMetaDataMap}.
	 */
	@Immutable
	private final Set<Signature> unconstrainedExecutables;

	/**
	 * Property meta data keyed against the property name
	 */
	@Immutable
	private final Map<String, PropertyMetaData> propertyMetaDataMap;

	/**
	 * The cascaded properties of this bean.
	 */
	@Immutable
	private final Set<Cascadable> cascadedProperties;

	/**
	 * The default groups sequence for this bean class.
	 */
	@Immutable
	private final List<Class<?>> defaultGroupSequence;

	/**
	 * The default group sequence provider.
	 *
	 * @see org.hibernate.validator.group.GroupSequenceProvider
	 * @see DefaultGroupSequenceProvider
	 */
	private final DefaultGroupSequenceProvider<? super T> defaultGroupSequenceProvider;

	private final Sequence defaultValidationSequence;

	/**
	 * The class hierarchy for this class starting with the class itself going up the inheritance chain. Interfaces
	 * are not included.
	 */
	@Immutable
	private final List<Class<? super T>> classHierarchyWithoutInterfaces;

	/**
	 * {code true} if the default group sequence is redefined, either via a group sequence redefinition or a group
	 * sequence provider.
	 */
	private final boolean defaultGroupSequenceRedefined;

	/**
	 * The resolved default group sequence.
	 */
	private final List<Class<?>> resolvedDefaultGroupSequence;

	/**
	 * The bean descriptor for this bean. Lazily created.
	 */
	private volatile BeanDescriptor beanDescriptor;

	/**
	 * The number of distinct interfaces declaring constraints, or 0 if none.
	 */
	private final int constraintDeclaringInterfaceCount;

	/**
	 * Whether tracking of processed beans should be enabled for objects of this type.
	 */
	private final boolean trackingEnabled;

	/**
	 * Creates a new {@link BeanMetaDataImpl}
	 *
	 * @param beanClass The Java type represented by this meta data object.
	 * @param defaultGroupSequence The default group sequence.
	 * @param defaultGroupSequenceProvider The default group sequence provider if set.
	 * @param constraintMetaDataSet All constraint meta data relating to the represented type.
	 */
	public BeanMetaDataImpl(Class<T> beanClass,
			List<Class<?>> defaultGroupSequence,
			DefaultGroupSequenceProvider<? super T> defaultGroupSequenceProvider,
			Set<ConstraintMetaData> constraintMetaDataSet,
			ValidationOrderGenerator validationOrderGenerator,
			ProcessedBeansTrackingVoter processedBeansTrackingVoter) {

		this.validationOrderGenerator = validationOrderGenerator;
		this.beanClass = beanClass;
		this.propertyMetaDataMap = newHashMap();

		Set<PropertyMetaData> propertyMetaDataSet = newHashSet();

		Set<ExecutableMetaData> executableMetaDataSet = newHashSet();
		Set<Signature> tmpUnconstrainedExecutables = newHashSet();

		boolean hasConstraints = false;
		Set<MetaConstraint<?>> classMetaConstraints = newHashSet();
		Set<MetaConstraint<?>> propertyMetaConstraints = newHashSet();

		for ( ConstraintMetaData constraintMetaData : constraintMetaDataSet ) {
			boolean elementHasConstraints = constraintMetaData.isCascading() || constraintMetaData.isConstrained();
			hasConstraints |= elementHasConstraints;

			if ( constraintMetaData.getKind() == ElementKind.PROPERTY ) {
				propertyMetaDataSet.add( (PropertyMetaData) constraintMetaData );
			}
			else if ( constraintMetaData.getKind() == ElementKind.BEAN ) {
				classMetaConstraints.addAll( ( (ClassMetaData) constraintMetaData ).getAllConstraints() );
			}
			else {
				ExecutableMetaData executableMetaData = (ExecutableMetaData) constraintMetaData;
				if ( elementHasConstraints ) {
					executableMetaDataSet.add( executableMetaData );
				}
				else {
					tmpUnconstrainedExecutables.addAll( executableMetaData.getSignatures() );
				}
			}
		}

		Set<Cascadable> cascadedProperties = newHashSet();

		for ( PropertyMetaData propertyMetaData : propertyMetaDataSet ) {
			propertyMetaDataMap.put( propertyMetaData.getName(), propertyMetaData );
			cascadedProperties.addAll( propertyMetaData.getCascadables() );
			propertyMetaConstraints.addAll( propertyMetaData.getAllConstraints() );
		}

		this.hasConstraints = hasConstraints;
		this.cascadedProperties = CollectionHelper.toImmutableSet( cascadedProperties );
		this.classMetaConstraints = indexedConstraints( classMetaConstraints );
		this.propertyMetaConstraints = indexedConstraints( propertyMetaConstraints );

		Set<MetaConstraint<?>> allMetaConstraints = newHashSet( classMetaConstraints.size() + propertyMetaConstraints.size() );
		allMetaConstraints.addAll( classMetaConstraints );
		allMetaConstraints.addAll( propertyMetaConstraints );

		this.allMetaConstraints = indexedConstraints( allMetaConstraints );

		this.classHierarchyWithoutInterfaces = CollectionHelper.toImmutableList( ClassHierarchyHelper.getHierarchy(
				beanClass,
				Filters.excludeInterfaces( beanClass )
		) );

		DefaultGroupSequenceContext<? super T> defaultGroupContext = getDefaultGroupSequenceData( beanClass, defaultGroupSequence, defaultGroupSequenceProvider, validationOrderGenerator );
		this.defaultGroupSequenceProvider = defaultGroupContext.defaultGroupSequenceProvider;
		this.defaultGroupSequence = CollectionHelper.toImmutableList( defaultGroupContext.defaultGroupSequence );
		this.defaultValidationSequence = defaultGroupContext.defaultValidationSequence;

		this.directClassMetaConstraints = getDirectConstraints( classMetaConstraints );
		this.directPropertyMetaConstraints = getDirectConstraints( propertyMetaConstraints );
		this.allDirectMetaConstraints = getDirectConstraints( allMetaConstraints );
		this.constraintDeclaringInterfaceCount = countConstraintDeclaringInterfaces( allMetaConstraints );

		this.executableMetaDataMap = CollectionHelper.toImmutableMap( bySignature( executableMetaDataSet ) );
		this.unconstrainedExecutables = CollectionHelper.toImmutableSet( tmpUnconstrainedExecutables );

		// We initialize those elements eagerly so that any eventual error is thrown when bootstrapping the bean metadata
		this.defaultGroupSequenceRedefined = this.defaultGroupSequence.size() > 1 || hasDefaultGroupSequenceProvider();
		this.resolvedDefaultGroupSequence = getDefaultGroupSequence( null );

		Vote processedBeansTrackingVote = processedBeansTrackingVoter.isEnabledForBean( beanClass, hasCascadables() );
		this.trackingEnabled = Vote.voteToTracking( processedBeansTrackingVote, this::hasCascadables );
	}

	public BeanMetaDataImpl(BeanMetaDataImpl<T> originalBeanMetaData, ProcessedBeansTrackingStrategy processedBeansTrackingStrategy,
			ProcessedBeansTrackingVoter processedBeansTrackingVoter) {
		this.validationOrderGenerator = originalBeanMetaData.validationOrderGenerator;
		this.beanClass = originalBeanMetaData.beanClass;
		this.propertyMetaDataMap = originalBeanMetaData.propertyMetaDataMap;
		this.hasConstraints = originalBeanMetaData.hasConstraints;
		this.cascadedProperties = originalBeanMetaData.cascadedProperties;
		this.allMetaConstraints = originalBeanMetaData.allMetaConstraints;
		this.allDirectMetaConstraints = originalBeanMetaData.allDirectMetaConstraints;
		this.classMetaConstraints = originalBeanMetaData.classMetaConstraints;
		this.propertyMetaConstraints = originalBeanMetaData.propertyMetaConstraints;
		this.directClassMetaConstraints = originalBeanMetaData.directClassMetaConstraints;
		this.directPropertyMetaConstraints = originalBeanMetaData.directPropertyMetaConstraints;
		this.constraintDeclaringInterfaceCount = originalBeanMetaData.constraintDeclaringInterfaceCount;
		this.classHierarchyWithoutInterfaces = originalBeanMetaData.classHierarchyWithoutInterfaces;
		this.defaultGroupSequenceProvider = originalBeanMetaData.defaultGroupSequenceProvider;
		this.defaultGroupSequence = originalBeanMetaData.defaultGroupSequence;
		this.defaultValidationSequence = originalBeanMetaData.defaultValidationSequence;
		Map<Signature, ExecutableMetaData> tempExecutableMetaDataMap = newHashMap();
		for ( Entry<Signature, ExecutableMetaData> executableMetaDataEntry : originalBeanMetaData.executableMetaDataMap.entrySet() ) {
			tempExecutableMetaDataMap.put( executableMetaDataEntry.getKey(),
					new ExecutableMetaData( executableMetaDataEntry.getValue(), processedBeansTrackingStrategy, processedBeansTrackingVoter ) );
		}
		this.executableMetaDataMap = CollectionHelper.toImmutableMap( tempExecutableMetaDataMap );
		this.unconstrainedExecutables = originalBeanMetaData.unconstrainedExecutables;
		this.defaultGroupSequenceRedefined = originalBeanMetaData.defaultGroupSequenceRedefined;
		this.resolvedDefaultGroupSequence = originalBeanMetaData.resolvedDefaultGroupSequence;

		Vote processedBeansTrackingVote = processedBeansTrackingVoter.isEnabledForBean( beanClass, hasCascadables() );
		this.trackingEnabled = Vote.voteToTracking( processedBeansTrackingVote, () -> processedBeansTrackingStrategy.isEnabledForBean( this.beanClass, hasCascadables() ) );
	}

	@Override
	public Class<T> getBeanClass() {
		return beanClass;
	}

	@Override
	public boolean hasConstraints() {
		return hasConstraints;
	}

	@Override
	public Map<Class<?>, Class<?>> maybeCreateValidatedInterfacesTrackingMap() {
		if ( constraintDeclaringInterfaceCount == 0 ) {
			return null;
		}
		return CollectionHelper.newHashMap( constraintDeclaringInterfaceCount );
	}

	@Override
	public BeanDescriptor getBeanDescriptor() {
		BeanDescriptor beanDescriptor = this.beanDescriptor;

		if ( beanDescriptor == null ) {
			synchronized (this) {
				beanDescriptor = this.beanDescriptor;

				if ( beanDescriptor == null ) {
					beanDescriptor = createBeanDescriptor( beanClass, classMetaConstraints, propertyMetaDataMap, executableMetaDataMap,
							defaultGroupSequenceRedefined, resolvedDefaultGroupSequence );

					this.beanDescriptor = beanDescriptor;
				}
			}
		}

		return beanDescriptor;
	}

	@Override
	public Set<Cascadable> getCascadables() {
		return cascadedProperties;
	}

	@Override
	public boolean hasCascadables() {
		return !cascadedProperties.isEmpty();
	}

	@Override
	public PropertyMetaData getMetaDataFor(String propertyName) {
		PropertyMetaData propertyMetaData = propertyMetaDataMap.get( propertyName );

		if ( propertyMetaData == null ) {
			throw LOG.getPropertyNotDefinedByValidatedTypeException( beanClass, propertyName );
		}

		return propertyMetaData;
	}

	@Override
	public List<MetaConstraint<?>> getClassMetaConstraints() {
		return classMetaConstraints;
	}

	@Override
	public List<MetaConstraint<?>> getPropertyMetaConstraints() {
		return propertyMetaConstraints;
	}

	@Override
	public List<MetaConstraint<?>> getAllMetaConstraints() {
		return allMetaConstraints;
	}

	@Override
	public List<MetaConstraint<?>> getDirectClassMetaConstraints() {
		return directClassMetaConstraints;
	}

	@Override
	public List<MetaConstraint<?>> getDirectPropertyMetaConstraints() {
		return directPropertyMetaConstraints;
	}

	@Override
	public List<MetaConstraint<?>> getAllDirectMetaConstraints() {
		return allDirectMetaConstraints;
	}

	@Override
	public Optional<ExecutableMetaData> getMetaDataFor(Executable executable) {
		Signature signature = ExecutableHelper.getSignature( executable );

		if ( unconstrainedExecutables.contains( signature ) ) {
			return Optional.empty();
		}

		ExecutableMetaData executableMetaData = executableMetaDataMap.get( signature );

		if ( executableMetaData == null ) {
			// there is no executable metadata - specified object and method do not match
			throw LOG.getMethodOrConstructorNotDefinedByValidatedTypeException(
					beanClass,
					executable
			);
		}

		return Optional.of( executableMetaData );
	}

	@Override
	public List<Class<?>> getDefaultGroupSequence(T beanState) {
		if ( hasDefaultGroupSequenceProvider() ) {
			List<Class<?>> providerDefaultGroupSequence = defaultGroupSequenceProvider.getValidationGroups( beanClass, beanState );
			return getValidDefaultGroupSequence( beanClass, providerDefaultGroupSequence );
		}

		return defaultGroupSequence;
	}

	@Override
	public Sequence getDefaultValidationSequence(T beanState) {
		if ( hasDefaultGroupSequenceProvider() ) {
			List<Class<?>> providerDefaultGroupSequence = defaultGroupSequenceProvider.getValidationGroups( beanClass, beanState );
			return validationOrderGenerator.getDefaultValidationSequence(
					beanClass,
					getValidDefaultGroupSequence( beanClass, providerDefaultGroupSequence )
			);
		}
		else {
			return defaultValidationSequence;
		}
	}

	@Override
	public boolean isDefaultGroupSequenceRedefined() {
		return defaultGroupSequenceRedefined;
	}

	@Override
	public List<Class<? super T>> getClassHierarchy() {
		return classHierarchyWithoutInterfaces;
	}

	@Override
	public boolean isTrackingEnabled() {
		return trackingEnabled;
	}

	private static BeanDescriptor createBeanDescriptor(Class<?> beanClass, List<MetaConstraint<?>> classMetaConstraints,
			Map<String, PropertyMetaData> propertyMetaDataMap, Map<Signature, ExecutableMetaData> executableMetaDataMap,
			boolean defaultGroupSequenceRedefined,
			List<Class<?>> resolvedDefaultGroupSequence) {
		Map<String, PropertyDescriptor> propertyDescriptors = getConstrainedPropertiesAsDescriptors(
				propertyMetaDataMap,
				defaultGroupSequenceRedefined,
				resolvedDefaultGroupSequence
		);

		Map<Signature, ExecutableDescriptorImpl> methodsDescriptors = getConstrainedMethodsAsDescriptors(
				executableMetaDataMap,
				defaultGroupSequenceRedefined,
				resolvedDefaultGroupSequence
		);

		Map<Signature, ConstructorDescriptor> constructorsDescriptors = getConstrainedConstructorsAsDescriptors(
				executableMetaDataMap,
				defaultGroupSequenceRedefined,
				resolvedDefaultGroupSequence
		);

		return new BeanDescriptorImpl(
				beanClass,
				getClassLevelConstraintsAsDescriptors( classMetaConstraints ),
				propertyDescriptors,
				methodsDescriptors,
				constructorsDescriptors,
				defaultGroupSequenceRedefined,
				resolvedDefaultGroupSequence
		);
	}

	private static Set<ConstraintDescriptorImpl<?>> getClassLevelConstraintsAsDescriptors(List<MetaConstraint<?>> constraints) {
		return constraints.stream()
				.map( MetaConstraint::getDescriptor )
				.collect( Collectors.toSet() );
	}

	private static Map<String, PropertyDescriptor> getConstrainedPropertiesAsDescriptors(Map<String, PropertyMetaData> propertyMetaDataMap,
			boolean defaultGroupSequenceIsRedefined, List<Class<?>> resolvedDefaultGroupSequence) {
		Map<String, PropertyDescriptor> theValue = newHashMap();

		for ( Entry<String, PropertyMetaData> entry : propertyMetaDataMap.entrySet() ) {
			if ( entry.getValue().isConstrained() && entry.getValue().getName() != null ) {
				theValue.put(
						entry.getKey(),
						entry.getValue().asDescriptor(
								defaultGroupSequenceIsRedefined,
								resolvedDefaultGroupSequence
						)
				);
			}
		}

		return theValue;
	}

	private static Map<Signature, ExecutableDescriptorImpl> getConstrainedMethodsAsDescriptors(
			Map<Signature, ExecutableMetaData> executableMetaDataMap,
			boolean defaultGroupSequenceIsRedefined, List<Class<?>> resolvedDefaultGroupSequence) {
		Map<Signature, ExecutableDescriptorImpl> constrainedMethodDescriptors = newHashMap();

		for ( ExecutableMetaData executableMetaData : executableMetaDataMap.values() ) {
			if ( executableMetaData.getKind() == ElementKind.METHOD
					&& executableMetaData.isConstrained() ) {
				ExecutableDescriptorImpl descriptor = executableMetaData.asDescriptor(
						defaultGroupSequenceIsRedefined,
						resolvedDefaultGroupSequence
				);

				for ( Signature signature : executableMetaData.getSignatures() ) {
					constrainedMethodDescriptors.put( signature, descriptor );
				}
			}
		}

		return constrainedMethodDescriptors;
	}

	private static Map<Signature, ConstructorDescriptor> getConstrainedConstructorsAsDescriptors(Map<Signature, ExecutableMetaData> executableMetaDataMap,
			boolean defaultGroupSequenceIsRedefined, List<Class<?>> resolvedDefaultGroupSequence) {
		Map<Signature, ConstructorDescriptor> constrainedMethodDescriptors = newHashMap();

		for ( ExecutableMetaData executableMetaData : executableMetaDataMap.values() ) {
			if ( executableMetaData.getKind() == ElementKind.CONSTRUCTOR && executableMetaData.isConstrained() ) {
				constrainedMethodDescriptors.put(
						// constructors never override, so there will be exactly one identifier
						executableMetaData.getSignatures().iterator().next(),
						executableMetaData.asDescriptor(
								defaultGroupSequenceIsRedefined,
								resolvedDefaultGroupSequence
						)
				);
			}
		}

		return constrainedMethodDescriptors;
	}

	private static <T> DefaultGroupSequenceContext<T> getDefaultGroupSequenceData(Class<?> beanClass, List<Class<?>> defaultGroupSequence,
			DefaultGroupSequenceProvider<? super T> defaultGroupSequenceProvider, ValidationOrderGenerator validationOrderGenerator) {
		if ( defaultGroupSequence != null && defaultGroupSequenceProvider != null ) {
			throw LOG.getInvalidDefaultGroupSequenceDefinitionException();
		}

		DefaultGroupSequenceContext<T> context = new DefaultGroupSequenceContext<>();

		if ( defaultGroupSequenceProvider != null ) {
			context.defaultGroupSequenceProvider = defaultGroupSequenceProvider;
			context.defaultGroupSequence = Collections.emptyList();
			context.defaultValidationSequence = null;
		}
		else if ( defaultGroupSequence != null && !defaultGroupSequence.isEmpty() ) {
			context.defaultGroupSequence = getValidDefaultGroupSequence( beanClass, defaultGroupSequence );
			context.defaultValidationSequence = validationOrderGenerator.getDefaultValidationSequence( beanClass, context.defaultGroupSequence );
		}
		else {
			context.defaultGroupSequence = DEFAULT_GROUP_SEQUENCE;
			context.defaultValidationSequence = Sequence.DEFAULT;
		}

		return context;
	}

	private List<MetaConstraint<?>> getDirectConstraints(Set<MetaConstraint<?>> metaConstraints) {
		Set<MetaConstraint<?>> constraints = newHashSet();

		Set<Class<?>> classAndInterfaces = newHashSet();
		classAndInterfaces.add( beanClass );
		classAndInterfaces.addAll( ClassHierarchyHelper.getDirectlyImplementedInterfaces( beanClass ) );

		for ( Class<?> clazz : classAndInterfaces ) {
			for ( MetaConstraint<?> metaConstraint : metaConstraints ) {
				if ( metaConstraint.getLocation().getDeclaringClass().equals( clazz ) ) {
					constraints.add( metaConstraint );
				}
			}
		}

		return indexedConstraints( constraints );
	}

	private static List<MetaConstraint<?>> indexedConstraints(Set<MetaConstraint<?>> constraints) {
		// Metadata builders deduplicate declarations in sets. Freeze the final set's iteration order once
		// so validation can traverse it by index without allocating an iterator for each bean and group.
		return List.copyOf( constraints );
	}

	private static int countConstraintDeclaringInterfaces(Set<MetaConstraint<?>> metaConstraints) {
		Set<Class<?>> interfaces = null;
		for ( MetaConstraint<?> metaConstraint : metaConstraints ) {
			if ( metaConstraint.getLocation().isDeclaredOnInterface() ) {
				if ( interfaces == null ) {
					interfaces = newHashSet();
				}
				interfaces.add( metaConstraint.getLocation().getDeclaringClass() );
			}
		}
		return interfaces != null ? interfaces.size() : 0;
	}

	/**
	 * Builds up the method meta data for this type; each meta-data entry will be stored under the signature of the
	 * represented method and all the methods it overrides.
	 */
	private Map<Signature, ExecutableMetaData> bySignature(Set<ExecutableMetaData> executables) {
		Map<Signature, ExecutableMetaData> theValue = newHashMap();

		for ( ExecutableMetaData executableMetaData : executables ) {
			for ( Signature signature : executableMetaData.getSignatures() ) {
				theValue.put( signature, executableMetaData );
			}
		}

		return theValue;
	}

	private static List<Class<?>> getValidDefaultGroupSequence(Class<?> beanClass, List<Class<?>> groupSequence) {
		List<Class<?>> validDefaultGroupSequence = new ArrayList<>();

		boolean groupSequenceContainsDefault = false;
		if ( groupSequence != null ) {
			for ( Class<?> group : groupSequence ) {
				if ( group.getName().equals( beanClass.getName() ) ) {
					validDefaultGroupSequence.add( Default.class );
					groupSequenceContainsDefault = true;
				}
				else if ( Group.isDefaultGroup( group ) ) {
					throw LOG.getNoDefaultGroupInGroupSequenceException();
				}
				else {
					validDefaultGroupSequence.add( group );
				}
			}
		}
		if ( !groupSequenceContainsDefault ) {
			throw LOG.getBeanClassMustBePartOfRedefinedDefaultGroupSequenceException( beanClass );
		}
		if ( LOG.isTraceEnabled() ) {
			LOG.tracef(
					"Members of the default group sequence for bean %s are: %s.",
					beanClass.getName(),
					validDefaultGroupSequence
			);
		}

		return validDefaultGroupSequence;
	}

	private boolean hasDefaultGroupSequenceProvider() {
		return defaultGroupSequenceProvider != null;
	}

	@Override
	public String toString() {
		return "BeanMetaDataImpl"
				+ "{beanClass=" + beanClass.getSimpleName()
				+ ", constraintCount=" + ( classMetaConstraints.size() + propertyMetaConstraints.size() )
				+ ", cascadedPropertiesCount=" + cascadedProperties.size()
				+ ", defaultGroupSequence=" + getDefaultGroupSequence( null ) + '}';
	}

	/**
	 * Default group declaration, provider and expanded sequence for a single bean type.
	 */
	private static class DefaultGroupSequenceContext<T> {
		List<Class<?>> defaultGroupSequence;
		DefaultGroupSequenceProvider<? super T> defaultGroupSequenceProvider;
		Sequence defaultValidationSequence;
	}
}
