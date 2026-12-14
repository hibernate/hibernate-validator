package org.hibernate.validator.internal.engine.path;

import java.io.Serial;
import java.io.Serializable;
import java.lang.invoke.MethodHandles;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import jakarta.validation.ElementKind;
import jakarta.validation.Path;
import jakarta.validation.Path.BeanNode;
import jakarta.validation.Path.ConstructorNode;
import jakarta.validation.Path.ContainerElementNode;
import jakarta.validation.Path.CrossParameterNode;
import jakarta.validation.Path.MethodNode;
import jakarta.validation.Path.ParameterNode;
import jakarta.validation.Path.PropertyNode;
import jakarta.validation.Path.ReturnValueNode;

import org.hibernate.validator.internal.util.Contracts;
import org.hibernate.validator.internal.util.TypeVariables;
import org.hibernate.validator.internal.util.logging.Log;
import org.hibernate.validator.internal.util.logging.LoggerFactory;

/**
 * Mutable implementation of a {@code Path.Node}.
 *
 * @author Hardy Ferentschik
 * @author Gunnar Morling
 * @author Guillaume Smet
 */
public class MutableNode
		implements Path.PropertyNode, Path.MethodNode, Path.ConstructorNode, Path.BeanNode, Path.ParameterNode, Path.ReturnValueNode, Path.CrossParameterNode, Path.ContainerElementNode,
		org.hibernate.validator.path.PropertyNode, org.hibernate.validator.path.ContainerElementNode, Serializable {
	@Serial
	private static final long serialVersionUID = 3259464108481054555L;
	private static final Class<?>[] EMPTY_CLASS_ARRAY = new Class<?>[] { };

	private static final Log LOG = LoggerFactory.make( MethodHandles.lookup() );

	static final MutableNode ROOT_NODE;

	static {
		ROOT_NODE = MutableNode.createBeanNode( null );
		ROOT_NODE.nodes = new MutableNode[] { ROOT_NODE };
		ROOT_NODE.hashCode();
	}

	private static final String INDEX_OPEN = "[";
	private static final String INDEX_CLOSE = "]";
	private static final String TYPE_PARAMETER_OPEN = "<";
	private static final String TYPE_PARAMETER_CLOSE = ">";

	public static final String RETURN_VALUE_NODE_NAME = "<return value>";
	public static final String CROSS_PARAMETER_NODE_NAME = "<cross-parameter>";
	public static final String ITERABLE_ELEMENT_NODE_NAME = "<iterable element>";
	public static final String LIST_ELEMENT_NODE_NAME = "<list element>";
	public static final String MAP_KEY_NODE_NAME = "<map key>";
	public static final String MAP_VALUE_NODE_NAME = "<map value>";

	private final MutableNode parent;
	private final int size;
	private String name;
	private ElementKind kind;
	private boolean isIterable;
	private Integer index;
	private Object key;

	//type-specific attributes
	private final Class<?>[] parameterTypes;
	private Integer parameterIndex;
	private Object value;
	private Class<?> containerClass;
	private Integer typeArgumentIndex;

	private int hashCode = -1;
	private String asString;
	private MutableNode[] nodes;

	private MutableNode(
			String name, MutableNode parent, boolean isIterable, Integer index, Object key, ElementKind kind, Class<?>[] parameterTypes,
			Integer parameterIndex, Object value, Class<?> containerClass, Integer typeArgumentIndex
	) {
		this.name = name;
		this.parent = parent;
		this.size = ( parent == null ? 0 : parent.size ) + 1;
		this.index = index;
		this.key = key;
		this.value = value;
		this.isIterable = isIterable;
		this.kind = kind;
		this.parameterTypes = parameterTypes;
		this.parameterIndex = parameterIndex;
		this.containerClass = containerClass;
		this.typeArgumentIndex = typeArgumentIndex;
	}

	public static MutableNode createNode(MutableNode parent) {
		return new MutableNode(
				null,
				parent,
				false,
				null,
				null,
				null,
				EMPTY_CLASS_ARRAY,
				null,
				null,
				null,
				null
		);
	}

	//TODO It would be nicer if we could return PropertyNode
	public static MutableNode createPropertyNode(String name, MutableNode parent) {
		return new MutableNode(
				name,
				parent,
				false,
				null,
				null,
				ElementKind.PROPERTY,
				EMPTY_CLASS_ARRAY,
				null,
				null,
				null,
				null
		);
	}

	public static MutableNode createContainerElementNode(String name, MutableNode parent) {
		return new MutableNode(
				name,
				parent,
				false,
				null,
				null,
				ElementKind.CONTAINER_ELEMENT,
				EMPTY_CLASS_ARRAY,
				null,
				null,
				null,
				null
		);
	}

	public static MutableNode createParameterNode(String name, MutableNode parent, int parameterIndex) {
		return new MutableNode(
				name,
				parent,
				false,
				null,
				null,
				ElementKind.PARAMETER,
				EMPTY_CLASS_ARRAY,
				parameterIndex,
				null,
				null,
				null
		);
	}

	public static MutableNode createCrossParameterNode(MutableNode parent) {
		return new MutableNode(
				CROSS_PARAMETER_NODE_NAME,
				parent,
				false,
				null,
				null,
				ElementKind.CROSS_PARAMETER,
				EMPTY_CLASS_ARRAY,
				null,
				null,
				null,
				null
		);
	}

	public static MutableNode createMethodNode(String name, MutableNode parent, Class<?>[] parameterTypes) {
		return new MutableNode( name, parent, false, null, null, ElementKind.METHOD, parameterTypes, null, null, null, null );
	}

	public static MutableNode createConstructorNode(String name, MutableNode parent, Class<?>[] parameterTypes) {
		return new MutableNode( name, parent, false, null, null, ElementKind.CONSTRUCTOR, parameterTypes, null, null, null, null );
	}

	public static MutableNode createBeanNode(MutableNode parent) {
		return new MutableNode(
				null,
				parent,
				false,
				null,
				null,
				ElementKind.BEAN,
				EMPTY_CLASS_ARRAY,
				null,
				null,
				null,
				null
		);
	}

	public static MutableNode createReturnValue(MutableNode parent) {
		return new MutableNode(
				RETURN_VALUE_NODE_NAME,
				parent,
				false,
				null,
				null,
				ElementKind.RETURN_VALUE,
				EMPTY_CLASS_ARRAY,
				null,
				null,
				null,
				null
		);
	}

	/** A plain extractor callback has no selector of its own. Enclosing selectors live on parent nodes. */
	public void clearIterableSelector() {
		if ( isIterable ) {
			isIterable = false;
			index = null;
			key = null;
			asString = null;
			hashCode = -1;
		}
	}

	public void makeIterable() {
		this.isIterable = true;
		this.index = null;
		this.key = null;
		this.asString = null;
		this.hashCode = -1;
	}

	public void makeIterableAndSetIndex(Integer index) {
		this.isIterable = true;
		this.index = index;
		this.key = null;
		this.asString = null;
		this.hashCode = -1;
	}

	public void makeIterableAndSetMapKey(Object key) {
		this.isIterable = true;
		this.index = null;
		this.key = key;
		this.asString = null;
		this.hashCode = -1;
	}

	public void setPropertyValue(Object value) {
		this.value = value;
	}

	public void setTypeParameter(Class<?> containerClass, Integer typeArgumentIndex) {
		this.typeArgumentIndex = typeArgumentIndex;
		this.containerClass = containerClass;
		this.asString = null;
		this.hashCode = -1;
	}

	public void reset() {
		isIterable = false;
		index = null;
		key = null;
		typeArgumentIndex = null;
		containerClass = null;
		value = null;
		asString = null;
		hashCode = -1;
	}

	@Override
	public final String getName() {
		return name;
	}

	@Override
	public final boolean isInIterable() {
		return parent != null && parent.isIterable();
	}

	public final boolean isIterable() {
		return isIterable;
	}

	@Override
	public final Integer getIndex() {
		if ( parent == null ) {
			return null;
		}
		else {
			return parent.index;
		}
	}

	@Override
	public final Object getKey() {
		if ( parent == null ) {
			return null;
		}
		else {
			return parent.key;
		}
	}

	@Override
	public Class<?> getContainerClass() {
		Contracts.assertTrue(
				kind == ElementKind.BEAN || kind == ElementKind.PROPERTY || kind == ElementKind.CONTAINER_ELEMENT,
				"getContainerClass() may only be invoked for nodes of type ElementKind.BEAN, ElementKind.PROPERTY or ElementKind.CONTAINER_ELEMENT."
		);
		if ( parent == null ) {
			return null;
		}
		return parent.containerClass;
	}

	@Override
	public Integer getTypeArgumentIndex() {
		Contracts.assertTrue(
				kind == ElementKind.BEAN || kind == ElementKind.PROPERTY || kind == ElementKind.CONTAINER_ELEMENT,
				"getTypeArgumentIndex() may only be invoked for nodes of type ElementKind.BEAN, ElementKind.PROPERTY or ElementKind.CONTAINER_ELEMENT."
		);
		if ( parent == null ) {
			return null;
		}
		return parent.typeArgumentIndex;
	}

	public final MutableNode getParent() {
		return parent;
	}

	@Override
	public ElementKind getKind() {
		return kind;
	}

	@Override
	public <T extends Path.Node> T as(Class<T> nodeType) {
		if ( ( kind == ElementKind.BEAN && nodeType == BeanNode.class )
				|| ( kind == ElementKind.CONSTRUCTOR && nodeType == ConstructorNode.class ) || ( kind == ElementKind.CROSS_PARAMETER && nodeType == CrossParameterNode.class )
				|| ( kind == ElementKind.METHOD && nodeType == MethodNode.class ) || ( kind == ElementKind.PARAMETER && nodeType == ParameterNode.class )
				|| ( kind == ElementKind.PROPERTY && ( nodeType == PropertyNode.class || nodeType == org.hibernate.validator.path.PropertyNode.class ) )
				|| ( kind == ElementKind.RETURN_VALUE && nodeType == ReturnValueNode.class )
				|| ( kind == ElementKind.CONTAINER_ELEMENT && ( nodeType == ContainerElementNode.class || nodeType == org.hibernate.validator.path.ContainerElementNode.class ) ) ) {
			return nodeType.cast( this );
		}

		throw LOG.getUnableToNarrowNodeTypeException( this.getClass(), kind, nodeType );
	}

	@Override
	public List<Class<?>> getParameterTypes() {
		return Arrays.asList( parameterTypes );
	}

	@Override
	public int getParameterIndex() {
		Contracts.assertTrue(
				kind == ElementKind.PARAMETER,
				"getParameterIndex() may only be invoked for nodes of type ElementKind.PARAMETER."
		);
		return parameterIndex;
	}

	@Override
	public Object getValue() {
		return value;
	}

	@Override
	public String toString() {
		return asString();
	}

	public final String asString() {
		if ( asString == null ) {
			asString = buildToString();
		}
		return asString;
	}

	private String buildToString() {
		StringBuilder builder = new StringBuilder();

		if ( getName() != null ) {
			builder.append( getName() );
		}

		if ( includeTypeParameterInformation( containerClass, typeArgumentIndex ) ) {
			builder.append( TYPE_PARAMETER_OPEN );
			builder.append( TypeVariables.getTypeParameterName( containerClass, typeArgumentIndex ) );
			builder.append( TYPE_PARAMETER_CLOSE );
		}

		if ( isIterable() ) {
			builder.append( INDEX_OPEN );
			if ( index != null ) {
				builder.append( index );
			}
			else if ( key != null ) {
				builder.append( key );
			}
			builder.append( INDEX_CLOSE );
		}

		return builder.toString();
	}

	// TODO: this is used to reduce the number of differences until we agree on the string representation
	// it introduces some inconsistent behavior e.g. you get '<V>' for a Multimap but not for a Map
	private static boolean includeTypeParameterInformation(Class<?> containerClass, Integer typeArgumentIndex) {
		if ( containerClass == null || typeArgumentIndex == null ) {
			return false;
		}

		if ( containerClass.getTypeParameters().length < 2 ) {
			return false;
		}
		if ( Map.class.isAssignableFrom( containerClass ) && typeArgumentIndex == 1 ) {
			return false;
		}
		return true;
	}

	public final int buildHashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ( ( index == null ) ? 0 : index );
		result = prime * result + ( isIterable ? 1231 : 1237 );
		result = prime * result + ( ( key == null ) ? 0 : key.hashCode() );
		result = prime * result + ( ( kind == null ) ? 0 : kind.ordinal() );
		result = prime * result + ( ( name == null ) ? 0 : name.hashCode() );
		result = prime * result + ( ( parameterIndex == null ) ? 0 : parameterIndex );
		result = prime * result + ( ( parameterTypes == null ) ? 0 : Arrays.hashCode( parameterTypes ) );
		result = prime * result + ( ( containerClass == null ) ? 0 : containerClass.hashCode() );
		result = prime * result + ( ( typeArgumentIndex == null ) ? 0 : typeArgumentIndex );
		return result & 0x7FFFFFFF;
	}

	@Override
	public int hashCode() {
		if ( hashCode == -1 ) {
			hashCode = buildHashCode();
		}

		return hashCode;
	}

	@Override
	public boolean equals(Object obj) {
		if ( this == obj ) {
			return true;
		}
		if ( obj == null ) {
			return false;
		}
		if ( getClass() != obj.getClass() ) {
			return false;
		}
		MutableNode other = (MutableNode) obj;
		return samePath( other );
	}

	boolean sameNode(MutableNode other) {
		if ( this == other ) {
			return true;
		}
		if ( other == null ) {
			return false;
		}
		if ( hashCode != -1 && other.hashCode != -1 && hashCode != other.hashCode ) {
			return false;
		}
		if ( index == null ) {
			if ( other.index != null ) {
				return false;
			}
		}
		else if ( !index.equals( other.index ) ) {
			return false;
		}
		if ( isIterable != other.isIterable ) {
			return false;
		}
		if ( key == null ) {
			if ( other.key != null ) {
				return false;
			}
		}
		else if ( !key.equals( other.key ) ) {
			return false;
		}
		if ( containerClass == null ) {
			if ( other.containerClass != null ) {
				return false;
			}
		}
		else if ( !containerClass.equals( other.containerClass ) ) {
			return false;
		}
		if ( typeArgumentIndex == null ) {
			if ( other.typeArgumentIndex != null ) {
				return false;
			}
		}
		else if ( !typeArgumentIndex.equals( other.typeArgumentIndex ) ) {
			return false;
		}
		if ( kind != other.kind ) {
			return false;
		}
		if ( name == null ) {
			if ( other.name != null ) {
				return false;
			}
		}
		else if ( !name.equals( other.name ) ) {
			return false;
		}
		if ( parameterIndex == null ) {
			if ( other.parameterIndex != null ) {
				return false;
			}
		}
		else if ( !parameterIndex.equals( other.parameterIndex ) ) {
			return false;
		}
		if ( parameterTypes == null ) {
			if ( other.parameterTypes != null ) {
				return false;
			}
		}
		else if ( !Arrays.equals( parameterTypes, other.parameterTypes ) ) {
			return false;
		}
		return true;
	}

	boolean samePath(MutableNode other) {
		if ( this.size != other.size ) {
			return false;
		}
		MutableNode curr = this;
		MutableNode otherCurr = other;
		while ( curr != null && otherCurr != null ) {
			if ( !curr.sameNode( otherCurr ) ) {
				return false;
			}
			otherCurr = otherCurr.parent;
			curr = curr.parent;
		}

		return curr == null && otherCurr == null;
	}

	public boolean isRootPath() {
		return parent == null && name == null;
	}

	static MutableNode[] constructPath(MutableNode leaf) {
		if ( leaf.parent == null ) {
			if ( leaf.nodes == null ) {
				leaf.nodes = new MutableNode[] { leaf };
			}
		}
		else {
			leaf.nodes = new MutableNode[leaf.size - 1];
			MutableNode curr = leaf;
			while ( curr.parent != null ) {
				leaf.nodes[curr.size - 2] = curr;
				curr = curr.parent;
			}
		}

		return leaf.nodes;
	}

	MaterializedNode[] partiallyInitializedMaterializedNodes() {
		MaterializedNode[] nodes = new MaterializedNode[size - 1];
		MutableNode curr = this;
		while ( curr.parent != null ) {
			nodes[curr.size - 2] = curr.materialize();
			curr = curr.parent;
		}
		return nodes;
	}

	MaterializedNode materialize() {
		return new MaterializedNode(
				name, size, isIterable, index, key, kind, parameterTypes,
				parameterIndex, value, containerClass, typeArgumentIndex
		);
	}

	boolean isSubPathOf(MutableNode other) {
		if ( this.size > other.size ) {
			return false;
		}
		MutableNode curr = this;
		MutableNode otherCurr = other;
		while ( otherCurr != null && !otherCurr.equals( this ) ) {
			otherCurr = otherCurr.parent;
		}
		if ( otherCurr == null ) {
			return false;
		}
		while ( !curr.isRootPath() && !otherCurr.isRootPath() ) {
			if ( !curr.equals( otherCurr ) ) {
				return false;
			}
			curr = curr.parent;
			otherCurr = otherCurr.parent;
		}

		return curr.isRootPath();
	}

	public boolean isSubPathOrContains(MutableNode other) {
		MutableNode curr;
		MutableNode otherCurr;
		if ( this.size > other.size ) {
			curr = other;
			otherCurr = this;
		}
		else {
			curr = this;
			otherCurr = other;
		}

		while ( otherCurr != null && !otherCurr.equals( curr ) ) {
			otherCurr = otherCurr.parent;
		}
		if ( otherCurr == null ) {
			return false;
		}
		while ( !curr.isRootPath() && !otherCurr.isRootPath() ) {
			if ( !curr.equals( otherCurr ) ) {
				return false;
			}
			curr = curr.parent;
			otherCurr = otherCurr.parent;
		}

		return curr.isRootPath() && otherCurr.isRootPath();
	}

	public void resetAsProperty(String resolvedPropertyName) {
		reset();
		this.name = resolvedPropertyName;
		this.kind = ElementKind.PROPERTY;
		this.parameterIndex = null;
	}

	public void resetAsBeanNode() {
		reset();
		this.kind = ElementKind.BEAN;
		this.name = null;
		this.parameterIndex = null;
	}

	public void resetAsParameter(String parameterName, int index) {
		reset();
		this.kind = ElementKind.PARAMETER;
		this.name = parameterName;
		this.parameterIndex = index;
	}

	public void resetAsReturnValue() {
		reset();
		this.name = RETURN_VALUE_NODE_NAME;
		this.kind = ElementKind.RETURN_VALUE;
		this.parameterIndex = null;
	}

	public void resetAsCrossParameter() {
		reset();
		this.name = CROSS_PARAMETER_NODE_NAME;
		this.kind = ElementKind.CROSS_PARAMETER;
		this.parameterIndex = null;
	}

	protected static class NodeIterator implements Iterator<Path.Node> {
		private final MutableNode[] array;
		private int index;

		public NodeIterator(MutableNode[] array) {
			this.array = array;
		}

		@Override
		public boolean hasNext() {
			return index < array.length;
		}

		@Override
		public Path.Node next() {
			if ( index < array.length ) {
				return array[index++];
			}
			throw new NoSuchElementException();
		}
	}
}
