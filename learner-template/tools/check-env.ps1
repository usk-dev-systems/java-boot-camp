# Ch0 環境構築の確認スクリプト
# 確認（読み取り）だけを行い、PC の設定は何も変更しない。
#
# 実行方法（リポジトリのフォルダで）:
#   powershell -ExecutionPolicy Bypass -File .\tools\check-env.ps1
#
# Windows PowerShell 5.1 で動くように書いている（Windows 11 に最初から入っている版）。
# このファイルは BOM 付き UTF-8 で保存すること。BOM がないと 5.1 が日本語を読み違える。

$results = New-Object System.Collections.Generic.List[object]

function Add-Result {
    param([string]$Item, [string]$Status, [string]$Detail)
    $results.Add([pscustomobject]@{ '項目' = $Item; '結果' = $Status; '内容' = $Detail })
}

# コマンドの出力を1つの文字列で返す。コマンドが見つからなければ $null を返す。
function Get-CommandOutput {
    param([string]$Command, [string[]]$Arguments)
    if (-not (Get-Command $Command -ErrorAction SilentlyContinue)) {
        return $null
    }
    # java -version などは標準エラーに出力するため、2>&1 でまとめて受け取り、文字列に直す
    $lines = & $Command @Arguments 2>&1 | ForEach-Object { $_.ToString() }
    return ($lines -join "`n").Trim()
}

function Find-InstallFolder {
    param([string[]]$Patterns)
    foreach ($pattern in $Patterns) {
        $found = Get-ChildItem -Path $pattern -Directory -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($found) {
            return $found.FullName
        }
    }
    return $null
}

# ---------- Git ----------
$gitVersion = Get-CommandOutput 'git' @('--version')
if ($null -eq $gitVersion) {
    Add-Result 'Git' 'NG' 'git が見つかりません。01 の 1-2 と 1-3 をやり直してください'
} else {
    Add-Result 'Git' 'OK' $gitVersion

    $gitName = Get-CommandOutput 'git' @('config', '--global', 'user.name')
    if ([string]::IsNullOrWhiteSpace($gitName)) {
        Add-Result 'Git の名前' 'NG' '未設定です。03 の 3-1 を行ってください'
    } else {
        Add-Result 'Git の名前' 'OK' $gitName
    }

    $gitEmail = Get-CommandOutput 'git' @('config', '--global', 'user.email')
    if ([string]::IsNullOrWhiteSpace($gitEmail)) {
        Add-Result 'Git のメールアドレス' 'NG' '未設定です。03 の 3-1 を行ってください'
    } elseif ($gitEmail -notmatch '@users\.noreply\.github\.com$') {
        Add-Result 'Git のメールアドレス' 'NG' "$gitEmail は公開されてしまうアドレスです。00 の 0-3 の noreply アドレスに設定し直してください（03 の 3-1）"
    } else {
        Add-Result 'Git のメールアドレス' 'OK' $gitEmail
    }

    $autocrlf = Get-CommandOutput 'git' @('config', '--global', 'core.autocrlf')
    if ($autocrlf -eq 'true') {
        Add-Result 'Git の改行コード設定' 'OK' 'core.autocrlf=true'
    } else {
        Add-Result 'Git の改行コード設定' '注意' "core.autocrlf=$autocrlf です。03 の 3-1 の3行目を実行してください"
    }
}

# ---------- Java ----------
$javaVersion = Get-CommandOutput 'java' @('-version')
if ($null -eq $javaVersion) {
    Add-Result 'Java（java）' 'NG' 'java が見つかりません。ターミナルを開き直すか、PC を再起動してください'
} elseif ($javaVersion -match 'version "21\.') {
    Add-Result 'Java（java）' 'OK' ($javaVersion -split "`n")[0]
} else {
    Add-Result 'Java（java）' 'NG' "21 ではありません: $(($javaVersion -split "`n")[0])。errors.md の「インストール」を見てください"
}

$javacVersion = Get-CommandOutput 'javac' @('-version')
if ($null -eq $javacVersion) {
    Add-Result 'Java（javac）' 'NG' 'javac が見つかりません。ターミナルを開き直すか、PC を再起動してください'
} elseif ($javacVersion -match '^javac 21\.') {
    Add-Result 'Java（javac）' 'OK' $javacVersion
} else {
    Add-Result 'Java（javac）' 'NG' "21 ではありません: $javacVersion"
}

if ([string]::IsNullOrWhiteSpace($env:JAVA_HOME)) {
    Add-Result 'JAVA_HOME' '注意' '未設定です。今すぐ困ることはありません。気になる場合は講師に相談してください'
} elseif ($env:JAVA_HOME -match 'jdk-21') {
    Add-Result 'JAVA_HOME' 'OK' $env:JAVA_HOME
} else {
    Add-Result 'JAVA_HOME' '注意' "21 以外の JDK を指しています: $($env:JAVA_HOME)"
}

# ---------- IntelliJ IDEA ----------
$ideaFolder = Find-InstallFolder @(
    "$env:ProgramFiles\JetBrains\IntelliJ IDEA*",
    "$env:LOCALAPPDATA\Programs\IntelliJ IDEA*"
)
if ($ideaFolder) {
    Add-Result 'IntelliJ IDEA' 'OK' $ideaFolder
} else {
    Add-Result 'IntelliJ IDEA' 'NG' 'インストール先が見つかりません。01 の 1-2 の IntelliJ の行を実行し直してください'
}

# ---------- MySQL ----------
$mysqlServices = @(Get-Service -Name 'MySQL*' -ErrorAction SilentlyContinue)
if ($mysqlServices.Count -eq 0) {
    Add-Result 'MySQL のサービス' 'NG' 'サービスが見つかりません。04 の 4-1（MySQL Configurator）を行ってください'
} else {
    $running = $mysqlServices | Where-Object { $_.Status -eq 'Running' } | Select-Object -First 1
    if ($running) {
        Add-Result 'MySQL のサービス' 'OK' "$($running.Name) が動いています"
    } else {
        Add-Result 'MySQL のサービス' 'NG' "$($mysqlServices[0].Name) が止まっています。管理者のターミナルで Start-Service $($mysqlServices[0].Name) を実行してください"
    }
}

# 3306 番ポートに接続できるか（MySQL が接続を受け付けているか）を確かめる
$client = New-Object System.Net.Sockets.TcpClient
try {
    $connect = $client.BeginConnect('127.0.0.1', 3306, $null, $null)
    if ($connect.AsyncWaitHandle.WaitOne(2000) -and $client.Connected) {
        Add-Result 'MySQL への接続（3306番）' 'OK' '接続できました'
    } else {
        Add-Result 'MySQL への接続（3306番）' 'NG' '2秒以内に応答がありません。MySQL のサービスが動いているか確認してください'
    }
} catch {
    Add-Result 'MySQL への接続（3306番）' 'NG' "接続できません: $($_.Exception.Message)"
} finally {
    $client.Close()
}

$mysqlVersion = Get-CommandOutput 'mysql' @('--version')
if ($null -eq $mysqlVersion) {
    Add-Result 'mysql コマンド' 'NG' '見つかりません。04 の 4-3 を行い、ターミナルを開き直してください'
} elseif ($mysqlVersion -match 'Ver 8\.4\.') {
    Add-Result 'mysql コマンド' 'OK' $mysqlVersion
} else {
    Add-Result 'mysql コマンド' '注意' "8.4 ではありません: $mysqlVersion。講師に伝えてください"
}

# PC 全体に入る場合（Program Files）と、自分のアカウントだけに入る場合（AppData\Local\Programs）がある
$workbenchFolder = Find-InstallFolder @(
    "$env:ProgramFiles\MySQL\MySQL Workbench*",
    "$env:LOCALAPPDATA\Programs\MySQL\MySQL Workbench*"
)
if ($workbenchFolder) {
    Add-Result 'MySQL Workbench' 'OK' $workbenchFolder
} else {
    Add-Result 'MySQL Workbench' 'NG' 'インストール先が見つかりません。01 の 1-2 の Workbench の行を実行し直してください'
}

# ---------- 学習用リポジトリ ----------
$repoRoot = Split-Path -Parent $PSScriptRoot
if ($null -ne $gitVersion) {
    $branch = Get-CommandOutput 'git' @('-C', $repoRoot, 'branch', '--show-current')
    if ($branch -eq 'ch01-java-basics') {
        Add-Result '作業ブランチ' 'OK' $branch
    } else {
        Add-Result '作業ブランチ' 'NG' "今のブランチは「$branch」です。03 の 3-4 を行ってください"
    }

    $remote = Get-CommandOutput 'git' @('-C', $repoRoot, 'remote', 'get-url', 'origin')
    # 新しい名前は java-bootcamp-＜氏名＞。すでに始めている人の旧名（java-bootcamp-learner）も、java-bootcamp- で始まるので OK になる
    if ($remote -match '/java-bootcamp-[A-Za-z0-9_-]+(\.git)?$') {
        Add-Result 'clone 元' 'OK' $remote
    } else {
        Add-Result 'clone 元' 'NG' "想定と違うリポジトリです: $remote。03 の 3-3 を確認してください"
    }
}

# ---------- 結果の表示 ----------
$results | Format-Table -AutoSize -Wrap

$ngCount = @($results | Where-Object { $_.'結果' -eq 'NG' }).Count
$warnCount = @($results | Where-Object { $_.'結果' -eq '注意' }).Count
if ($ngCount -gt 0) {
    Write-Host "NG が $ngCount 件あります。「内容」の手順に戻って直し、もう一度実行してください。" -ForegroundColor Red
    exit 1
} elseif ($warnCount -gt 0) {
    Write-Host "NG はありません（注意が $warnCount 件）。Ch0 は完了です。結果を講師に送ってください。" -ForegroundColor Yellow
} else {
    Write-Host 'すべての項目が OK です。Ch0 は完了です。結果を講師に送ってください。' -ForegroundColor Green
}
