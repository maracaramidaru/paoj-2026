package biblioteca;

import com.pao.proiect.biblioteca.exception.BookNotAvailableException;
import com.pao.proiect.biblioteca.exception.CustomerNotFoundException;
import com.pao.proiect.biblioteca.model.*;
import com.pao.proiect.biblioteca.repository.*;
import com.pao.proiect.biblioteca.service.*;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        BookService     bookService     = BookService.getInstance();
        CustomerService customerService = CustomerService.getInstance();
        LoanService     loanService     = LoanService.getInstance();
        ReviewService   reviewService   = ReviewService.getInstance();

        BookRepository      bookRepo      = new BookRepository();
        CustomerRepository  customerRepo  = new CustomerRepository();
        LoanRepository      loanRepo      = new LoanRepository();
        ReviewRepository    reviewRepo    = new ReviewRepository();
        LibrarianRepository librarianRepo = new LibrarianRepository();

        Category fiction  = new Category("Fictiune");
        Category scifi    = new Category("SF");

        Book b1 = new Book(1, "Morometii",          "Marin Preda",   1955, new ISBN("978-973-46-1234-1"), fiction);
        Book b2 = new Book(2, "Ion",                "Liviu Rebreanu",1920, new ISBN("978-973-46-1234-2"), fiction);
        Book b3 = new Book(3, "Dune",               "Frank Herbert", 1965, new ISBN("978-973-46-1234-3"), scifi);
        Book b4 = new Book(4, "1984",               "George Orwell", 1949, new ISBN("978-973-46-1234-4"), scifi);

        Customer c1 = new Customer(1, "Ion Popescu");
        Customer c2 = new Customer(2, "Maria Ionescu");

        System.out.println("\n===== ACTIUNEA 1: Adauga carti =====");
        bookService.addBook(b1);
        bookService.addBook(b2);
        bookService.addBook(b3);
        bookService.addBook(b4);

        bookRepo.save(b1);
        bookRepo.save(b2);
        bookRepo.save(b3);
        bookRepo.save(b4);

        System.out.println("\n===== ACTIUNEA 2: Inregistreaza cititori =====");
        customerService.registerCustomer(c1);
        customerService.registerCustomer(c2);

        customerRepo.save(c1);
        customerRepo.save(c2);

        System.out.println("\n===== ACTIUNEA 3: Cauta carte dupa titlu =====");
        List<Book> rezultate = bookService.searchByTitle("ion");
        System.out.println("Rezultate cautare 'ion':");
        rezultate.forEach(b -> System.out.println("  " + b));

        System.out.println("\n===== ACTIUNEA 4: Listeaza toate cartile =====");
        bookService.listAll();

        System.out.println("\n===== ACTIUNEA 5: Listeaza toti cititorii =====");
        customerService.listAll();

        System.out.println("\n===== ACTIUNEA 6: Imprumuta carte (cu tranzactie JDBC) =====");
        try {
            loanService.borrowBook(b1, c1);
            loanService.borrowBook(b3, c2);
        } catch (BookNotAvailableException e) {
            System.out.println("Eroare imprumut: " + e.getMessage());
        }

        System.out.println("\n===== ACTIUNEA 7: Imprumuturi active (in memorie) =====");
        loanService.showActiveLoans();

        System.out.println("\n===== ACTIUNEA 8: Returneaza carte =====");
        loanService.returnBook(b1);

        System.out.println("\n===== ACTIUNEA 9: Adauga recenzii =====");
        Review r1 = new Review(b1, c1, "Capodopera literaturii romane!", 5);
        Review r2 = new Review(b3, c2, "SF clasic, obligatoriu de citit.", 5);
        reviewService.addReview(r1);
        reviewService.addReview(r2);

        reviewRepo.save(r1);
        reviewRepo.save(r2);

        System.out.println("\n===== ACTIUNEA 10: Cauta cititor si afiseaza istoricul =====");
        try {
            Customer gasit = customerService.findById(1);
            System.out.println("Cititor gasit: " + gasit);
            customerService.showLoanHistory(1);
        } catch (CustomerNotFoundException e) {
            System.out.println("Eroare: " + e.getMessage());
        }

        System.out.println("\n===== DEMO CRUD JDBC – BookRepository =====");
        System.out.println("Toate cartile din DB:");
        bookRepo.findAll().forEach(b -> System.out.println("  " + b));

        System.out.println("\nCauta cartea cu ID=2 din DB:");
        bookRepo.findById(2).ifPresent(b -> System.out.println("  " + b));

        System.out.println("\nUpdate carte ID=2 (schimba available):");
        b2.setAvailable(false);
        bookRepo.update(b2);
        bookRepo.findById(2).ifPresent(b -> System.out.println("  Dupa update: " + b));
        b2.setAvailable(true);
        bookRepo.update(b2);

        System.out.println("\nToți cititorii din DB:");
        customerRepo.findAll().forEach(c -> System.out.println("  " + c));

        System.out.println("\n===== DEMO CRUD JDBC - LibrarianRepository =====");
        Librarian lib1 = new Librarian(1, "Ana Georgescu", "Sala de lectura");
        Librarian lib2 = new Librarian(2, "Mihai Dumitrescu", "Arhiva");
        librarianRepo.save(lib1);
        librarianRepo.save(lib2);
        System.out.println("Toti bibliotecarii din DB:");
        librarianRepo.findAll().forEach(l -> System.out.println("  " + l));
        librarianRepo.findById(1).ifPresent(l -> System.out.println("FindById: " + l));
        lib1.setDepartment("Sala de Informatica");
        librarianRepo.update(lib1);
        librarianRepo.findById(1).ifPresent(l -> System.out.println("Dupa update: " + l));
        librarianRepo.delete(1);
        librarianRepo.delete(2);
        System.out.println("Dupa delete: " + librarianRepo.findAll().size() + " bibliotecari in DB.");

        System.out.println("\nToate recenziile din DB:");
        reviewRepo.findAll().forEach(rev -> System.out.println("  " + rev));

        System.out.println("\n===== JOIN 1: Top carti imprumutate cu categorie =====");
        bookRepo.getTopBorrowedBooksWithCategory()
                .forEach(s -> System.out.println("  " + s));

        System.out.println("\n===== JOIN 2: Cititori cu numarul de imprumuturi active =====");
        customerRepo.getCustomersWithActiveLoanCount()
                .forEach(s -> System.out.println("  " + s));

        System.out.println("\n===== JOIN 3: Imprumuturi active cu detalii cititor+carte =====");
        loanRepo.getActiveLoansWithDetails()
                .forEach(s -> System.out.println("  " + s));

        System.out.println("\n===== DEMO exceptie: imprumut carte indisponibila =====");
        try {
            loanService.borrowBook(b3, c1);
        } catch (BookNotAvailableException e) {
            System.out.println("Exceptie prinsa corect: " + e.getMessage());
        }

        System.out.println("\n===== DEMO delete din DB =====");

        reviewRepo.delete(1);
        reviewRepo.delete(2);
        loanRepo.delete(1);
        loanRepo.delete(2);
        bookRepo.delete(1);
        bookRepo.delete(2);
        bookRepo.delete(3);
        bookRepo.delete(4);
        customerRepo.delete(1);
        customerRepo.delete(2);
        System.out.println("Date test sterse din DB.");

        System.out.println("\n===== TOATE ACTIUNILE AU FOST DEMONSTRATE =====");
        System.out.println("Verificati fisierul audit.csv pentru log-ul actiunilor.");
    }
}
