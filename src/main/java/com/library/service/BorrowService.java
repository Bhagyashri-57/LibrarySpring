package com.library.service;

import com.library.model.Book;
import com.library.model.BorrowRecord;
import com.library.repository.BookRepository;
import com.library.repository.BorrowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BorrowService {

    private final BorrowRepository borrowRepository;
    private final BookRepository bookRepository;

    public BorrowRecord borrowBook(Long userId, Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        if (!book.isAvailable()) {
            throw new RuntimeException("Book is already checked out");
        }

        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusDays(14);

        BorrowRecord record = new BorrowRecord();
        record.setUserId(userId);
        record.setBookId(bookId);
        record.setBorrowDate(today);
        record.setDueDate(dueDate);

        book.setAvailable(false);
        book.setDueDate(dueDate);
        bookRepository.save(book);

        return borrowRepository.save(record);
    }

    public Map<String, Object> returnBook(Long userId, Long bookId) {
        BorrowRecord record = borrowRepository
                .findByUserIdAndBookIdAndReturnDateIsNull(userId, bookId)
                .orElseThrow(() -> new RuntimeException("No active borrow record found"));

        LocalDate today = LocalDate.now();
        long overdueDays = ChronoUnit.DAYS.between(record.getDueDate(), today);
        double fine = overdueDays > 0 ? overdueDays * 2.0 : 0;

        record.setReturnDate(today);
        record.setFine(fine);
        borrowRepository.save(record);

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));
        book.setAvailable(true);
        book.setDueDate(null);
        bookRepository.save(book);

        return Map.of(
                "message", fine > 0 ? "Returned late. Fine applied." : "Returned on time. No fine.",
                "overdueDays", overdueDays > 0 ? overdueDays : 0,
                "fine", fine
        );
    }

    public List<BorrowRecord> getActiveBorrowsByUser(Long userId) {
        return borrowRepository.findByUserIdAndReturnDateIsNull(userId);
    }
}
