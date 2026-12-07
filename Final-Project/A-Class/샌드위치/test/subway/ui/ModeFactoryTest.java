package subway.ui;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import subway.AppContext;
import subway.DemoData;
import subway.domain.user.Guest;
import subway.domain.user.Member;
import subway.domain.user.StoreStaff;
import subway.domain.user.User;
import subway.repository.DataStore;
import subway.repository.MemoryOrderRepository;
import subway.repository.MemoryUserRepository;

import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ModeFactoryTest {

    @TempDir
    Path tempDir;

    private ModeFactory factory;

    @BeforeEach
    void setUp() {
        AppContext context = new AppContext(new ConsoleInput(new Scanner("")), DemoData.menu(),
                new MemoryUserRepository(), new MemoryOrderRepository(), new DataStore(tempDir.resolve("data.dat")));
        factory = new ModeFactory(context);
    }

    @Test
    @DisplayName("회원과 비회원은 고객 모드, 매장 직원은 매장 모드가 열린다 (if/instanceof 없이)")
    void modeByUserType() {
        User member = new Member("lee", "이샌드", 0);
        User guest = new Guest(1);
        User staff = new StoreStaff("staff", "박매니저");

        assertTrue(member.accept(factory) instanceof CustomerMode);
        assertTrue(guest.accept(factory) instanceof CustomerMode);
        assertTrue(staff.accept(factory) instanceof StoreMode);
    }
}
