package com.epilogue.admin.common.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 树形工具类测试。
 */
class TreeUtilsTest {

    /** 测试用节点。 */
    static class Node implements TreeUtils.TreeNode<Node> {
        final Long id;
        final Long parentId;
        List<Node> children;

        Node(Long id, Long parentId) {
            this.id = id;
            this.parentId = parentId;
        }

        @Override public Long getId() { return id; }
        @Override public Long getParentId() { return parentId; }
        @Override public List<Node> getChildren() { return children; }
        @Override public void setChildren(List<Node> children) { this.children = children; }
    }

    @Test
    @DisplayName("空列表返回空树")
    void emptyList() {
        assertTrue(TreeUtils.buildTree(new ArrayList<Node>(), 0L).isEmpty());
        assertTrue(TreeUtils.buildTree(null, 0L).isEmpty());
    }

    @Test
    @DisplayName("按 parentId 构建两层树")
    void buildTwoLevel() {
        List<Node> flat = new ArrayList<>(List.of(
                new Node(1L, 0L),
                new Node(2L, 1L),
                new Node(3L, 1L),
                new Node(4L, 0L)
        ));
        List<Node> roots = TreeUtils.buildTree(flat, 0L);
        assertEquals(2, roots.size());
        Node root1 = roots.stream().filter(n -> n.id == 1L).findFirst().orElseThrow();
        assertEquals(2, root1.getChildren().size());
    }

    @Test
    @DisplayName("父节点缺失时子节点被丢弃（不进入根）")
    void orphanDropped() {
        List<Node> flat = new ArrayList<>(List.of(
                new Node(1L, 0L),
                new Node(2L, 999L) // 父不存在
        ));
        List<Node> roots = TreeUtils.buildTree(flat, 0L);
        assertEquals(1, roots.size());
    }

    @Test
    @DisplayName("parentId 为 null 视为根节点")
    void nullParentIsRoot() {
        List<Node> flat = new ArrayList<>(List.of(new Node(1L, null)));
        assertEquals(1, TreeUtils.buildTree(flat, 0L).size());
    }

    @Test
    @DisplayName("扁平化深度优先遍历还原全部节点")
    void flatten() {
        List<Node> flat = new ArrayList<>(List.of(
                new Node(1L, 0L),
                new Node(2L, 1L),
                new Node(3L, 2L)
        ));
        List<Node> roots = TreeUtils.buildTree(flat, 0L);
        List<Node> flattened = TreeUtils.flattenTree(roots);
        assertEquals(3, flattened.size());
    }

    @Test
    @DisplayName("扁平化空树返回空列表")
    void flattenEmpty() {
        assertTrue(TreeUtils.flattenTree(null).isEmpty());
        assertTrue(TreeUtils.flattenTree(new ArrayList<Node>()).isEmpty());
    }
}
