package com.example.shinsei.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AppConfig {

    // 「今の日時」を Clock から取るようにしておくと、テストで日時を固定できる
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    /*
     * パスワードのハッシュ化。社員の登録（Ch5）でも使うため、認証の設定（SecurityConfig）とは分けてここに置く。
     * 学習者版では、Ch7 で認証を追加する前から、ハッシュ化だけのライブラリ（spring-security-crypto）を入れておく。
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
