package org.hibernate.validator.internal.engine.groups;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import jakarta.validation.GroupSequence;
import jakarta.validation.groups.Default;

import org.hibernate.validator.internal.util.logging.Log;
import org.hibernate.validator.internal.util.logging.LoggerFactory;

/**
 * Helper class used to order groups and sequences into the right order for validation.
 *
 * @author Hardy Ferentschik
 * @author Kevin Pollet &lt;kevin.pollet@serli.com&gt; (C) 2011 SERLI
 */
public class ValidationOrderGenerator {

	private static final Log LOG = LoggerFactory.make( MethodHandles.lookup() );

	private static final Class<?>[] DEFAULT_INHERITED_GROUPS = Default.class.getInterfaces();

	private final ConcurrentMap<Class<?>, Sequence> resolvedSequences = new ConcurrentHashMap<Class<?>, Sequence>();

	/**
	 * Creates a {@link ValidationOrder} for the given validation group.
	 *
	 * @param group the group to get as order
	 * @param expand whether the given group should be expanded (i.e. flattened it
	 * to its members if it is a sequence or group extending another
	 * group) or not
	 *
	 * @return a {@link ValidationOrder} for the given validation group
	 */
	public ValidationOrder getValidationOrder(Class<?> group, boolean expand) {
		if ( group == Default.class ) {
			return ValidationOrder.DEFAULT_GROUP;
		}

		if ( expand ) {
			return getValidationOrder( Collections.<Class<?>>singletonList( group ) );
		}
		else {
			return new ValidationOrder( List.of( new Group( group ) ), List.of() );
		}
	}

	/**
	 * Generates a order of groups and sequences for the specified validation groups.
	 *
	 * @param groups the groups specified at the validation call
	 *
	 * @return an instance of {@code ValidationOrder} defining the order in which validation has to occur
	 */
	public ValidationOrder getValidationOrder(Collection<Class<?>> groups) {
		if ( groups == null || groups.isEmpty() ) {
			throw LOG.getAtLeastOneGroupHasToBeSpecifiedException();
		}

		// HV-621 - if we deal with the Default group we return the default ValidationOrder. No need to
		// process Default as other groups which saves several reflection calls (HF)
		boolean singleGroup = groups.size() == 1;
		if ( singleGroup && groups.contains( Default.class ) ) {
			return ValidationOrder.DEFAULT_GROUP;
		}

		for ( Class<?> clazz : groups ) {
			if ( !clazz.isInterface() ) {
				throw LOG.getGroupHasToBeAnInterfaceException( clazz );
			}
		}

		List<Group> ordinaryGroups = null;
		List<Sequence> sequences = List.of();
		for ( Class<?> clazz : groups ) {
			if ( clazz != Default.class && isGroupSequence( clazz ) ) {
				sequences = insertSequence( resolveNamedSequence( clazz ), sequences );
			}
			else {
				Group group = clazz == Default.class ? Group.DEFAULT_GROUP : new Group( clazz );
				Class<?>[] inheritedGroups = clazz == Default.class ? DEFAULT_INHERITED_GROUPS : clazz.getInterfaces();
				if ( singleGroup && inheritedGroups.length == 0 ) {
					return new ValidationOrder( List.of( group ), List.of() );
				}
				if ( ordinaryGroups == null ) {
					ordinaryGroups = new ArrayList<>( 5 );
				}
				insertGroup( group, ordinaryGroups );
				insertInheritedGroups( inheritedGroups, ordinaryGroups );
			}
		}

		return new ValidationOrder( ordinaryGroups == null ? List.of() : ordinaryGroups, sequences );
	}

	public Sequence getDefaultValidationSequence(Class<?> clazz, List<Class<?>> defaultGroupSequence) {
		return resolveExpandedSequence( clazz, defaultGroupSequence.toArray( new Class<?>[defaultGroupSequence.size()] ) );
	}

	private boolean isGroupSequence(Class<?> clazz) {
		return clazz.getAnnotation( GroupSequence.class ) != null;
	}

	/**
	 * Recursively add inherited groups into the group chain.
	 *
	 * @param inheritedGroups the direct superinterfaces of the group
	 * @param chain the group chain we are currently building
	 */
	private void insertInheritedGroups(Class<?>[] inheritedGroups, List<Group> chain) {
		for ( Class<?> inheritedGroup : inheritedGroups ) {
			Group group = new Group( inheritedGroup );
			insertGroup( group, chain );
			insertInheritedGroups( inheritedGroup.getInterfaces(), chain );
		}
	}

	private static void insertGroup(Group group, List<Group> groups) {
		if ( !groups.contains( group ) ) {
			groups.add( group );
		}
	}

	private static List<Sequence> insertSequence(Sequence sequence, List<Sequence> sequences) {
		if ( sequences.isEmpty() ) {
			return List.of( sequence );
		}
		for ( int i = 0; i < sequences.size(); i++ ) {
			// Named sequences are canonical within this generator.
			if ( sequences.get( i ) == sequence ) {
				return sequences;
			}
		}
		if ( sequences.size() == 1 ) {
			Sequence first = sequences.get( 0 );
			sequences = new ArrayList<>( 5 );
			sequences.add( first );
		}
		sequences.add( sequence );
		return sequences;
	}

	private Sequence resolveNamedSequence(Class<?> sequenceClass) {
		Sequence cached = resolvedSequences.get( sequenceClass );
		if ( cached != null ) {
			return cached;
		}
		Sequence sequence = resolveExpandedSequence( sequenceClass, sequenceClass.getAnnotation( GroupSequence.class ).value() );
		cached = resolvedSequences.putIfAbsent( sequenceClass, sequence );
		return cached == null ? sequence : cached;
	}

	private Sequence resolveExpandedSequence(Class<?> sequenceClass, Class<?>[] sequenceElements) {
		Sequence sequence = resolveSequence( sequenceClass, sequenceElements, new ArrayList<>() );
		sequence.expandInheritedGroups();
		return sequence;
	}

	private Sequence resolveSequence(Class<?> sequenceClass, Class<?>[] sequenceElements, List<Class<?>> processedSequences) {
		if ( processedSequences.contains( sequenceClass ) ) {
			throw LOG.getCyclicDependencyInGroupsDefinitionException();
		}
		else {
			processedSequences.add( sequenceClass );
		}
		List<Group> resolvedSequenceGroups = new ArrayList<Group>();
		for ( Class<?> clazz : sequenceElements ) {
			if ( isGroupSequence( clazz ) ) {
				Sequence tmpSequence = resolveSequence( clazz, clazz.getAnnotation( GroupSequence.class ).value(), processedSequences );
				addGroups( resolvedSequenceGroups, tmpSequence.getComposingGroups() );
			}
			else {
				List<Group> list = new ArrayList<Group>();
				list.add( new Group( clazz ) );
				addGroups( resolvedSequenceGroups, list );
			}
		}
		return new Sequence( sequenceClass, resolvedSequenceGroups );
	}

	private void addGroups(List<Group> resolvedGroupSequence, List<Group> groups) {
		for ( Group tmpGroup : groups ) {
			if ( resolvedGroupSequence.contains( tmpGroup )
					&& resolvedGroupSequence.indexOf( tmpGroup ) < resolvedGroupSequence.size() - 1 ) {
				throw LOG.getUnableToExpandGroupSequenceException();
			}
			resolvedGroupSequence.add( tmpGroup );
		}
	}

	@Override
	public String toString() {
		final StringBuilder sb = new StringBuilder();
		sb.append( "ValidationOrderGenerator" );
		sb.append( "{resolvedSequences=" ).append( resolvedSequences );
		sb.append( '}' );
		return sb.toString();
	}
}
