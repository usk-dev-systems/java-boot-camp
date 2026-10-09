package com.example.shinsei.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

// 画面から受け取ったページ番号と件数を、安全な範囲にそろえる（page は 0 以上、size は 1〜100。03-api.md）
final class Paging {

    static final int MAX_SIZE = 100;

    private Paging() {
    }

    static Pageable of(int page, int size) {
        return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_SIZE));
    }
}
