package bootcamp.ch02;

import static bootcamp.ch02.Ch02Objects.add;
import static bootcamp.ch02.Ch02Objects.department;
import static bootcamp.ch02.Ch02Objects.directory;
import static bootcamp.ch02.Ch02Objects.employee;
import static bootcamp.ch02.Ch02Objects.type;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bootcamp.check.Checker;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ch02-06 社員名簿（List・Map・enum）")
class Ch0206CollectionTest {

    @Test
    @DisplayName("RequestStatus：3つの状態があり、日本語の表示名を返す")
    @SuppressWarnings({"unchecked", "rawtypes"})
    void request_status() {
        Class enumType = type("RequestStatus");
        assertTrue(enumType.isEnum(), "RequestStatus は enum で作ってください");
        assertEquals(3, enumType.getEnumConstants().length, "状態の数が3つではありません");
        assertEquals("申請中", Checker.call(Enum.valueOf(enumType, "APPLIED"), "getLabel"));
        assertEquals("承認済み", Checker.call(Enum.valueOf(enumType, "APPROVED"), "getLabel"));
        assertEquals("却下", Checker.call(Enum.valueOf(enumType, "REJECTED"), "getLabel"));
    }

    @Test
    @DisplayName("EmployeeDirectory：追加した社員の数と、登録順の一覧を返す")
    void size_and_findAll() {
        Object directory = sampleDirectory();
        assertEquals(3, Checker.call(directory, "size"));
        List<?> all = (List<?>) Checker.call(directory, "findAll");
        assertEquals(List.of("E001", "E002", "E003"), ids(all), "登録した順番で返してください");
    }

    @Test
    @DisplayName("EmployeeDirectory：社員番号で探す（いなければ null）")
    void findById() {
        Object directory = sampleDirectory();
        Object found = Checker.call(directory, "findById", new Class<?>[] {String.class}, "E002");
        assertEquals("佐藤 花子", Checker.call(found, "getName"));
        assertNull(Checker.call(directory, "findById", new Class<?>[] {String.class}, "E999"), "いない社員番号のときは null を返してください");
    }

    @Test
    @DisplayName("EmployeeDirectory：部署名で絞り込む")
    void findByDepartmentName() {
        Object directory = sampleDirectory();
        List<?> dev = (List<?>) Checker.call(directory, "findByDepartmentName", new Class<?>[] {String.class}, "開発部");
        assertEquals(List.of("E002", "E003"), ids(dev));
        List<?> none = (List<?>) Checker.call(directory, "findByDepartmentName", new Class<?>[] {String.class}, "営業部");
        assertTrue(none.isEmpty(), "該当する社員がいないときは空のリストを返してください（null ではなく）");
    }

    @Test
    @DisplayName("EmployeeDirectory：部署名ごとの人数を Map で返す")
    void countByDepartmentName() {
        Map<?, ?> counts = (Map<?, ?>) Checker.call(sampleDirectory(), "countByDepartmentName");
        assertEquals(Map.of("人事部", 1, "開発部", 2), counts);
    }

    @Test
    @DisplayName("findAll で受け取ったリストを変更しても、名簿の中身は変わらない")
    void findAll_returns_copy() {
        Object directory = sampleDirectory();
        List<?> all = (List<?>) Checker.call(directory, "findAll");
        try {
            all.clear();
        } catch (UnsupportedOperationException e) {
            // 変更できないリストを返している場合も、中身は守られているので問題ない
        }
        assertEquals(3, Checker.call(directory, "size"), "findAll の戻り値を変更したら、名簿の中身まで変わってしまいました");
    }

    static Object sampleDirectory() {
        Object hr = department("D01", "人事部");
        Object dev = department("D02", "開発部");
        Object directory = directory();
        add(directory, employee("E001", "山田 太郎", hr, 280000));
        add(directory, employee("E002", "佐藤 花子", dev, 250000));
        add(directory, employee("E003", "鈴木 一郎", dev, 320000));
        return directory;
    }

    static List<Object> ids(List<?> employees) {
        List<Object> ids = new ArrayList<>();
        for (Object employee : employees) {
            ids.add(Checker.call(employee, "getEmployeeId"));
        }
        return ids;
    }
}
