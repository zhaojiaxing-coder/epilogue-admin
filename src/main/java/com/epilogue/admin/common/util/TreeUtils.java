package com.epilogue.admin.common.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 通用树形结构工具类。
 * <p>支持将扁平列表按 parentId 构建为树形结构，以及树的扁平化。</p>
 *
 * @author epilogue
 */
public final class TreeUtils {

    private TreeUtils() {}

    /**
     * 将扁平列表构建为树形结构。
     *
     * @param list     原始列表（所有节点）
     * @param rootId   根节点 parentId 值（通常为 0 或 null）
     * @param <T>      节点类型
     * @return 根节点列表（每个节点的 children 已填充）
     */
    public static <T extends TreeNode<T>> List<T> buildTree(List<T> list, Long rootId) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, T> nodeMap = list.stream()
                .collect(Collectors.toMap(TreeNode::getId, Function.identity(), (a, b) -> a));
        List<T> roots = new ArrayList<>();
        for (T node : list) {
            Long parentId = node.getParentId();
            if (parentId == null || parentId.equals(rootId) || parentId.equals(0L)) {
                roots.add(node);
            } else {
                T parent = nodeMap.get(parentId);
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(node);
                }
            }
        }
        return roots;
    }

    /**
     * 将树形结构扁平化为列表（按深度优先遍历）。
     *
     * @param tree 根节点列表
     * @param <T>  节点类型
     * @return 扁平列表
     */
    public static <T extends TreeNode<T>> List<T> flattenTree(List<T> tree) {
        List<T> result = new ArrayList<>();
        if (tree == null) {
            return result;
        }
        for (T node : tree) {
            result.add(node);
            if (node.getChildren() != null && !node.getChildren().isEmpty()) {
                result.addAll(flattenTree(node.getChildren()));
            }
        }
        return result;
    }

    /**
     * 树节点接口，实体类实现此接口即可使用 {@link TreeUtils}。
     */
    public interface TreeNode<T> {
        Long getId();
        Long getParentId();
        List<T> getChildren();
        void setChildren(List<T> children);
    }

}
