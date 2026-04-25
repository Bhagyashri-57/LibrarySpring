package com.library.controller;

import com.library.model.BorrowRecord;
import com.library.service.BorrowService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/borrow")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;

    @PostMapping
    public BorrowRecord borrowBook(@RequestParam Long userId, @RequestParam Long bookId) {
        return borrowService.borrowBook(userId, bookId);
    }

    @PostMapping("/return")
    public Map<String, Object> returnBook(@RequestParam Long userId, @RequestParam Long bookId) {
        return borrowService.returnBook(userId, bookId);
    }

    @GetMapping("/active")
    public List<BorrowRecord> getActiveBorrows(@RequestParam Long userId) {
        return borrowService.getActiveBorrowsByUser(userId);
    }
}
