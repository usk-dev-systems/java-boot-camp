# 付録B：MyBatis を読む

想定時間：3時間（Ch6 の後、Ch7 の週末に読む）

国内の既存のシステムでは、Spring Data JPA ではなく **MyBatis** で DB とやり取りしていることがよくあります。この付録は、MyBatis のコードを **読めるようになる** ためのものです。このアプリに MyBatis を入れたり、書いたりする必要はありません。

---

## 1. JPA と MyBatis の違い

| | Spring Data JPA（このアプリ） | MyBatis |
|---|---|---|
| SQL を誰が書くか | **JPA が作る**（メソッド名、JPQL） | **自分で書く**（XML か アノテーション） |
| Java とテーブルの対応 | Entity に `@Entity`・`@ManyToOne` などを書く | SQL の結果の列を、Java のクラスのフィールドに対応させる（`resultType`・`resultMap`） |
| 得意なこと | 単純な CRUD を少ないコードで書ける | 複雑な SQL（集計・多くのテーブルの JOIN）を、そのまま書ける。どんな SQL が実行されるかが一目で分かる |
| 変更の自動検出（Ch6 の 03） | ある | **ない**。更新は UPDATE 文を自分で書いて呼ぶ |

MyBatis では、Ch3 で書いた SQL が、ほぼそのまま Java のコードの中に出てきます。**SQL が読めれば、MyBatis のコードの半分は読めます**。

## 2. Mapper：interface と XML の組

MyBatis では、DB とやり取りする部品を **Mapper** と呼びます。このアプリの Repository にあたります。

### interface（Java）

```java
package com.example.shinsei.mapper;

@Mapper                                         // ① MyBatis の Mapper だという目印。Spring の Bean になる
public interface DepartmentMapper {

    List<Department> findAll();                 // ② メソッドの名前で、XML の SQL と結びつく

    Department findById(Long id);               // 見つからなければ null が返る（Optional ではない）

    int insert(Department department);          // ③ 戻り値は、変更した行の数

    int update(Department department);

    int deleteById(Long id);

    boolean existsByCode(String code);
}
```

Spring Data JPA と違い、**メソッドの名前から SQL は作られません**。`findAll` という名前でも、中身の SQL は次の XML に自分で書きます。

### XML（SQL）

`src/main/resources/com/example/shinsei/mapper/DepartmentMapper.xml` のように、interface と同じパッケージの場所に置くのが一般的です。

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "https://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.example.shinsei.mapper.DepartmentMapper">     <!-- ① どの interface の SQL か -->

    <select id="findAll" resultType="com.example.shinsei.entity.Department">   <!-- ② id が interface のメソッド名 -->
        SELECT id, code, name, extension
        FROM departments
        ORDER BY code
    </select>

    <select id="findById" resultType="com.example.shinsei.entity.Department">
        SELECT id, code, name, extension
        FROM departments
        WHERE id = #{id}                                                         <!-- ③ 引数の値が入る -->
    </select>

    <insert id="insert" useGeneratedKeys="true" keyProperty="id">               <!-- ④ 振られた id を Java に戻す -->
        INSERT INTO departments (code, name, extension)
        VALUES (#{code}, #{name}, #{extension})                                  <!-- ⑤ 引数のオブジェクトの getter の値 -->
    </insert>

    <update id="update">
        UPDATE departments
        SET code = #{code}, name = #{name}, extension = #{extension}
        WHERE id = #{id}
    </update>

    <delete id="deleteById">
        DELETE FROM departments WHERE id = #{id}
    </delete>

    <select id="existsByCode" resultType="boolean">
        SELECT COUNT(*) > 0 FROM departments WHERE code = #{code}
    </select>
</mapper>
```

| 書き方 | 意味 |
|---|---|
| `<mapper namespace="…">` | この XML が、どの interface の SQL か |
| `<select id="findAll">` | interface の `findAll` メソッドの SQL |
| `resultType="…Department"` | 結果の1行を、このクラスのオブジェクトにする。列名とフィールド名で対応させる |
| `#{id}` | 引数の値を、安全に埋め込む（下の 4） |
| `useGeneratedKeys="true" keyProperty="id"` | AUTO_INCREMENT で振られた id を、渡したオブジェクトの `id` に入れる |

> 列名（`employee_code`）とフィールド名（`employeeCode`）の違いは、設定 `mybatis.configuration.map-underscore-to-camel-case: true` を入れると、自動で対応します（JPA と同じ）。現場の設定ファイルで見かけたら、この意味です。

### 演習 2-1（15分）

上の XML を見て、次の Java の呼び出しで、どんな SQL が実行されるかを書いてください。

1. `departmentMapper.findById(2L)`
2. `departmentMapper.existsByCode("D01")`

## 3. 条件で変わる SQL（動的 SQL）

検索の条件が「入力されたときだけ」付く SQL は、`<if>`・`<where>` で書きます。

```xml
<select id="search" resultType="com.example.shinsei.entity.Employee">
    SELECT id, employee_code, name, email, role, department_id, hired_on
    FROM employees
    <where>                                          <!-- 中に条件が1つでもあれば WHERE を付け、先頭の AND を消す -->
        <if test="name != null and name != ''">
            AND name LIKE CONCAT('%', #{name}, '%')
        </if>
        <if test="departmentId != null">
            AND department_id = #{departmentId}
        </if>
    </where>
    ORDER BY employee_code
</select>
```

| `name` | `departmentId` | 実行される SQL の WHERE |
|---|---|---|
| `山` | `null` | `WHERE name LIKE CONCAT('%', ?, '%')` |
| `null` | `2` | `WHERE department_id = ?` |
| `山` | `2` | `WHERE name LIKE … AND department_id = ?` |
| `null` | `null` | WHERE なし（全員） |

Ch10 で書いた JPQL の `(:status IS NULL OR r.status = :status)` と、同じことをしています。

> 引数が2つ以上あるときは、interface のメソッドで `@Param("name") String name, @Param("departmentId") Long departmentId` のように名前を付けます。

## 4. #{} と ${}：必ず見分ける

MyBatis には、値を埋め込む書き方が2つあります。**この違いは、セキュリティに直結します**。

| 書き方 | 動き | 安全か |
|---|---|---|
| `#{name}` | `?` にして、値を別に渡す（PreparedStatement） | **安全** |
| `${name}` | 値を、**文字列として SQL にそのままつなぐ** | **危険**（SQL インジェクション） |

```xml
<!-- 危険な例：画面から送られた値を ${} で埋め込んでいる -->
SELECT * FROM employees WHERE name = '${name}'
```

`name` に `' OR '1'='1` を送られると、`WHERE name = '' OR '1'='1'` になり、全員のデータが返ってしまいます。

- **画面や API から来た値には、必ず `#{}` を使う**
- `${}` は、並び替えの列名（`ORDER BY ${sort}`）のように、`?` にできない場所で使われることがあります。その場合でも、値をそのまま使わず、決められた値（`name`・`hired_on` など）かを Java で確かめてから渡すのが決まりです

> 現場のコードで `${` を見つけたら、**その値がどこから来ているか** を必ず確かめてください。レビューでも、真っ先に見られるところです。

## 5. JOIN の結果を、オブジェクトに組み立てる（resultMap）

社員と部署を JOIN して、社員のオブジェクトの中に部署のオブジェクトを入れたいときは、`resultMap` で対応を書きます。

```xml
<resultMap id="employeeWithDepartment" type="com.example.shinsei.entity.Employee">
    <id property="id" column="id"/>
    <result property="employeeCode" column="employee_code"/>
    <result property="name" column="name"/>
    <association property="department" javaType="com.example.shinsei.entity.Department">   <!-- 多対一 -->
        <id property="id" column="department_id"/>
        <result property="name" column="department_name"/>
    </association>
</resultMap>

<select id="findWithDepartment" resultMap="employeeWithDepartment">
    SELECT e.id, e.employee_code, e.name, d.id AS department_id, d.name AS department_name
    FROM employees e
    JOIN departments d ON d.id = e.department_id
    WHERE e.id = #{id}
</select>
```

| 書き方 | JPA でいうと |
|---|---|
| `<association>` | `@ManyToOne`（1つのオブジェクト） |
| `<collection>` | `@OneToMany`（オブジェクトのリスト） |

JPA では `@EntityGraph` で「一緒に取ってくる」と書くだけでしたが、MyBatis では、**JOIN の SQL と、列とフィールドの対応を、すべて自分で書きます**。そのぶん、実行される SQL がはっきり分かります（N+1 も起きにくい）。

## 6. アノテーションで書く Mapper

短い SQL は、XML ではなく、interface のメソッドに直接書くこともあります。

```java
@Mapper
public interface DepartmentMapper {

    @Select("SELECT id, code, name FROM departments ORDER BY code")
    List<Department> findAll();

    @Delete("DELETE FROM departments WHERE id = #{id}")
    int deleteById(Long id);
}
```

## 7. Service から使う

Service からの使い方は、Repository とほとんど同じです（DI でコンストラクタに受け取る）。違うのは、次の点です。

| | JPA（このアプリ） | MyBatis |
|---|---|---|
| 見つからないとき | `Optional` が空 | `null` が返る。`if (department == null)` で確かめる |
| 更新 | Entity の値を変えるだけ（変更の自動検出） | `departmentMapper.update(department)` を **必ず呼ぶ** |
| `@Transactional` | 同じように付ける | 同じように付ける |

```java
@Transactional
public DepartmentResponse update(Long id, DepartmentForm form) {
    Department department = departmentMapper.findById(id);
    if (department == null) {
        throw new ResourceNotFoundException("部署（ID: " + id + "）が見つかりません");
    }
    department.update(form.getCode(), form.getName(), form.getExtension());
    departmentMapper.update(department);          // MyBatis では、自分で UPDATE を呼ぶ
    return DepartmentResponse.from(department);
}
```

## 8. pom.xml と設定で見かけるもの

| 見かけるもの | 意味 |
|---|---|
| `mybatis-spring-boot-starter`（pom.xml） | MyBatis を Spring Boot で使うためのライブラリ |
| `mybatis.mapper-locations: classpath:mapper/*.xml` | XML の置き場所 |
| `mybatis.configuration.map-underscore-to-camel-case: true` | 列名の `_` とフィールド名の大文字を、自動で対応させる |
| `@MapperScan("com.example.….mapper")` | このパッケージの interface を、すべて Mapper にする（`@Mapper` を1つずつ付ける代わり） |

## 9. 練習問題

1. このアプリの `EmployeeRepository` の `existsByDepartmentId(Long departmentId)` を、MyBatis の XML で書くと、どうなりますか？
2. 次の XML の危ないところを指摘し、直してください

   ```xml
   <select id="findByCode" resultType="com.example.shinsei.entity.Department">
       SELECT * FROM departments WHERE code = '${code}'
   </select>
   ```

3. JPA で `department.update(…)` だけで更新できていたのに、MyBatis では `departmentMapper.update(…)` を呼ぶ必要があるのはなぜですか？
