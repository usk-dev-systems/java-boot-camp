/**
 * 学習者の追加と、シート名の同期を行う Apps Script（長期版の進捗管理スプレッドシート用）。
 *
 * 【注意】この環境（Linux・Google に未接続）では動かせないため、動作は未検証です。
 * 取り込んだスプレッドシートで、先に「テスト用の学習者」で試してから使ってください。
 * うまく動かないときは、docs/long-term-ver/04_gantt-spreadsheet.md の「手動で追加する手順」で同じことができます。
 *
 * 使い方：スプレッドシートの「拡張機能」→「Apps Script」に、このファイルの中身を貼り付けて保存し、
 * 画面を開き直すと、メニュー「学習者管理」が出ます。初回は、実行の許可を求められます。
 */

// ---- シートの場所（tools/long-term/build.py と同じ。変えたら両方を直す）----
const OVERVIEW = '全体進捗一覧';
const TEMPLATE = 'テンプレート';
const NON_LEARNER = [OVERVIEW, 'カリキュラム', '祝日', TEMPLATE];
const OVERVIEW_FIRST = 24;   // 一覧の学習者の最初の行
const OVERVIEW_LAST = 73;    // 一覧の学習者の最後の行（50人分）
const KIND_COL = 4;          // D列：「予定」「実績」
const INPUT_COL_FIRST = 5;   // E列〜I列：実績の入力欄（開始日・終了日・進捗率・ステータス・備考）
const INPUT_COLS = 5;

function onOpen() {
  SpreadsheetApp.getUi()
    .createMenu('学習者管理')
    .addItem('学習者を追加', 'addLearner')
    .addItem('シート名を一覧と各シートに反映', 'syncNames')
    .addItem('本人だけが実績を編集できるように保護', 'protectCurrentLearnerSheet')
    .addToUi();
}

/** 学習者を1人追加する：テンプレートを複製 → 名前 → 入力欄 → 一覧に登録 → 保護。 */
function addLearner() {
  const ui = SpreadsheetApp.getUi();
  const ask = (msg, def) => {
    const r = ui.prompt(msg, def ? '（標準：' + def + '）' : '', ui.ButtonSet.OK_CANCEL);
    if (r.getSelectedButton() !== ui.Button.OK) return null;
    return r.getResponseText().trim() || def || '';
  };
  const name = ask('学習者の名前（シート名になります）');
  if (!name) return;
  const ss = SpreadsheetApp.getActive();
  if (ss.getSheetByName(name)) { ui.alert('同じ名前のシートがあります：' + name); return; }
  const email = ask('本人の Google アカウントのメールアドレス（空欄なら保護は後で）');
  const start = ask('学習の開始日（例：2027-01-04）');
  if (!start) return;
  const weekday = ask('平日の学習時間（h/日）', '2');
  const weekend = ask('休日の学習時間（h/日）', '5');
  const review = ask('週次レビューの時間（h/週）', '2');
  const reviewDay = ask('レビューの曜日（土 か 日）', '日');

  const sheet = ss.getSheetByName(TEMPLATE).copyTo(ss).setName(name);
  sheet.showSheet();
  sheet.getRange('B1').setValue(name);
  sheet.getRange('C3').setValue(new Date(start));
  sheet.getRange('C4').setValue(Number(weekday));
  sheet.getRange('C5').setValue(Number(weekend));
  sheet.getRange('C6').setValue(Number(review));
  sheet.getRange('C7').setValue(reviewDay);
  registerInOverview_(name);
  if (email) protectLearnerSheet_(sheet, email);
  ss.setActiveSheet(sheet);
  ui.alert('追加しました：' + name + (email ? '' : '\n（保護は、メニューの「本人だけが実績を編集できるように保護」で設定してください）'));
}

/** 一覧の A 列に、学習者のシート名を並べる。各学習者のシートの B1（名前）も、シート名にそろえる。 */
function syncNames() {
  const ss = SpreadsheetApp.getActive();
  const names = ss.getSheets().map(s => s.getName()).filter(n => NON_LEARNER.indexOf(n) < 0);
  const overview = ss.getSheetByName(OVERVIEW);
  const range = overview.getRange(OVERVIEW_FIRST, 1, OVERVIEW_LAST - OVERVIEW_FIRST + 1, 1);
  const values = range.getValues().map(() => ['']);
  names.slice(0, values.length).forEach((n, i) => { values[i][0] = n; });
  range.setValues(values);
  names.forEach(n => ss.getSheetByName(n).getRange('B1').setValue(n));
  SpreadsheetApp.getUi().alert('反映しました（学習者 ' + names.length + ' 人）');
}

/** 今開いている学習者のシートを、メールアドレスを聞いて保護する。 */
function protectCurrentLearnerSheet() {
  const ui = SpreadsheetApp.getUi();
  const sheet = SpreadsheetApp.getActiveSheet();
  if (NON_LEARNER.indexOf(sheet.getName()) >= 0) { ui.alert('学習者のシートを開いてから実行してください'); return; }
  const r = ui.prompt('本人の Google アカウントのメールアドレス', '', ui.ButtonSet.OK_CANCEL);
  if (r.getSelectedButton() !== ui.Button.OK) return;
  protectLearnerSheet_(sheet, r.getResponseText().trim());
  ui.alert('保護しました：' + sheet.getName());
}

// ---------------------------------------------------------------- 内部の処理
function registerInOverview_(name) {
  const overview = SpreadsheetApp.getActive().getSheetByName(OVERVIEW);
  const col = overview.getRange(OVERVIEW_FIRST, 1, OVERVIEW_LAST - OVERVIEW_FIRST + 1, 1).getValues();
  const i = col.findIndex(row => row[0] === '' || row[0] === name);
  if (i < 0) throw new Error('一覧に空きがありません（' + (OVERVIEW_LAST - OVERVIEW_FIRST + 1) + ' 人まで）');
  overview.getRange(OVERVIEW_FIRST + i, 1).setValue(name);
}

/**
 * 実績の入力欄（「実績」の行の E〜I 列）だけを、本人と講師が編集できるようにする。
 * ほかの範囲（予定・数式・日付）は、講師だけが編集できる。
 * 講師は、スクリプトのプロパティ TEACHERS（カンマ区切りのメールアドレス）か、ファイルの所有者。
 */
function protectLearnerSheet_(sheet, studentEmail) {
  const teachers = (PropertiesService.getScriptProperties().getProperty('TEACHERS') || '')
    .split(',').map(s => s.trim()).filter(Boolean);
  const owner = SpreadsheetApp.getActive().getOwner();
  if (owner) teachers.push(owner.getEmail());

  // 既存の保護を消してから、作り直す
  sheet.getProtections(SpreadsheetApp.ProtectionType.SHEET).forEach(p => p.remove());
  sheet.getProtections(SpreadsheetApp.ProtectionType.RANGE).forEach(p => p.remove());

  const kinds = sheet.getRange(1, KIND_COL, sheet.getLastRow(), 1).getValues();
  const inputRanges = [];
  kinds.forEach((row, i) => {
    if (row[0] === '実績') inputRanges.push(sheet.getRange(i + 1, INPUT_COL_FIRST, 1, INPUT_COLS));
  });

  // 実績の入力欄ごとに、本人と講師だけが編集できる保護を付ける
  inputRanges.forEach(range => {
    const p = range.protect().setDescription('実績の入力欄（' + studentEmail + ' と講師）');
    p.removeEditors(p.getEditors());
    p.addEditors(teachers.concat([studentEmail]));
    if (p.canDomainEdit()) p.setDomainEdit(false);
  });

  // シート全体は講師だけ。実績の入力欄は、上の保護で本人にも開ける
  const whole = sheet.protect().setDescription('学習者のシート（講師のみ。実績の入力欄を除く）');
  whole.removeEditors(whole.getEditors());
  whole.addEditors(teachers);
  if (whole.canDomainEdit()) whole.setDomainEdit(false);
  whole.setUnprotectedRanges(inputRanges);
}
