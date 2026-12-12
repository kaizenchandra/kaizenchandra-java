package com.kaizenchandra.problemsolving.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class ListNode {
    public final int val;
    public ListNode next;

    public ListNode() {
        this.val = 0;
    }
}
