# Gitについて
### GitとGitHubの違い
GitとGitHubは異なるものである.
- Git: ファイルの変更履歴を管理するためのソフトウェア.
- GitHub: Gitを利用したリポジトリをインターネット上で管理・共有するためのサービス.

### リポジトリ
リポジトリ (Repository) とは, ファイルやその変更履歴を管理する場所である.
- ローカルリポジトリ: 自分のコンピュータ上に存在するリポジトリ.
- リモートリポジトリ: サーバ上に存在し, 複数人で共有するリポジトリ.

GitHub上に作成したリポジトリは, リモートリポジトリとして利用できる.

### Gitの基本的な仕組み
Gitでは, ファイルの変更からコミットまでに3つの領域を経由する.

1. Working Directory: ファイルを編集する作業領域.
2. Staging Area: コミットに含める変更を選択する領域.
3. Repository: コミットされた変更履歴を保存する領域.


## Gitの設定
### ユーザー名
```bash
git config --global user.name "Your Name"
```

コミットの作成者名として使用される. GitHub IDを利用する.

### メールアドレス
```bash
git config --global user.email "your@example.com"
```

コミットの作成者メールアドレスとして使用される.
プライバシーの都合から, GitHubダミーのメールアドレス (noreplyアドレス) の利用を勧める. [参考](https://qiita.com/sta/items/982ab68e8220a81d485c).

### 設定の確認
```bash
git config --list
```

設定されている内容を一覧表示する.

なお, `--global` を指定すると, 現在のユーザーのすべてのリポジトリに設定が適用される. リポジトリごとに設定したい場合は `--global` を省略する.

## Gitでよく使うコマンド
### バージョン・設定
#### git version
```bash
git version
```

インストールされているGitのバージョンを表示する.

#### git config
```bash
git config --list
git config user.name
git config user.email
```

Gitの設定を確認・変更する.

### リポジトリの取得・管理
#### git init
```bash
git init
```

現在のディレクトリに新しいGitリポジトリを作成する.

#### git clone
```bash
git clone <repository-url>
```

指定したリモートリポジトリをローカルに複製する.

#### git remote
```bash
git remote
git remote -v
git remote add origin <repository-url>
```

リモートリポジトリの登録や確認を行う. `origin` は, 一般的に使用されるリモートリポジトリの名前である.

#### git status
```bash
git status
```

現在のファイルの変更状態を確認する. 変更されたファイルやステージングされたファイルなどを表示する.

### ブランチの操作
#### git branch
```bash
git branch
git branch <branch-name>
git branch -d <branch-name>
```

ブランチの一覧表示, 作成, 削除を行う. ブランチ (Branch) とは, コミット履歴を分岐させて, 独立して開発を進めるための仕組みである.

#### git checkout
```bash
git checkout <branch-name>
```

指定したブランチに切り替える. また, 特定のコミットやファイルの状態を操作する機能も持つ.

#### git switch
```bash
git switch <branch-name>
git switch -c <branch-name>
```

ブランチを切り替える. `-c` を指定すると, 新しいブランチを作成して切り替える. `git checkout` のブランチ操作に特化したコマンドであり, 現在はこちらの利用が推奨される.

#### git merge
```bash
git merge <branch-name>
```

指定したブランチの変更を現在のブランチに統合する. 必要に応じてマージコミットが作成される.

#### git rebase
```bash
git rebase <branch-name>
```

現在のブランチのコミットを, 指定したブランチの最新コミットの後ろに付け替える. 履歴を直線的に整理できるが, コミット履歴を書き換える操作であるため, 共有済みのコミットに対しては注意が必要である.

### ファイルの変更・コミット
#### git diff
```bash
git diff
git diff --staged
```

ファイルの変更差分を表示する.
- `git diff`: Working DirectoryとStaging Areaの差分.
- `git diff --staged`: Staging Areaと直近のコミットの差分.

#### git add
```bash
git add <file>
git add .
```

ファイルの変更をStaging Areaに追加する. `git add .` は現在のディレクトリ以下の変更をまとめてステージングする.

#### git restore
```bash
git restore <file>
git restore --staged <file>
```

ファイルの変更を取り消す.
- `git restore <file>`: ステージング前の変更を破棄する.
- `git restore --staged <file>`: ステージングを解除する.

変更を破棄すると, その内容は基本的に失われるため注意する.

#### git reset
```bash
git reset <file>
git reset --soft HEAD~1
git reset --mixed HEAD~1
git reset --hard HEAD~1
```

ステージングやコミットを取り消す.
- `--soft`: コミットだけを取り消し, 変更はステージングされた状態で残す.
- `--mixed`: コミットとステージングを取り消し, 変更は作業ディレクトリに残す. デフォルトの動作.
- `--hard`: コミットとステージングを取り消し, 作業ディレクトリの変更も破棄する.

`HEAD~1` は直前のコミットを意味する.

#### git commit
```bash
git commit -m "Commit message"
```

Staging Areaに登録された変更をコミットとして記録する. コミット (Commit) とは, ある時点のファイルの状態を変更履歴として保存することである.

#### git log
```bash
git log
git log --oneline
git log --graph --oneline --all
```

コミット履歴を表示する.
- `--oneline`: コミットを1行ずつ表示する.
- `--graph`: ブランチの分岐や統合をグラフ形式で表示する.
- `--all`: すべてのブランチの履歴を表示する.

#### git revert
```bash
git revert <commit-id>
```

指定したコミットの変更を打ち消す新しいコミットを作成する.

過去のコミット履歴そのものは変更しないため, すでに共有されているコミットを取り消す場合に適している.

### リモートリポジトリとの同期
#### git fetch

```bash
git fetch
```

リモートリポジトリの変更履歴を取得する. 取得した変更はローカルのリモート追跡ブランチに反映されるが, 現在のブランチには自動的に統合されない.

#### git pull
```bash
git pull
```

リモートリポジトリの変更を取得し, 現在のブランチに統合する. 基本的には `git fetch` と `git merge` を組み合わせた操作である. 設定によっては `git rebase` が使用される.

#### git push
```bash
git push
git push -u origin <branch-name>
```

ローカルリポジトリのコミットをリモートリポジトリに送信する.

`-u` は, リモートブランチを追跡先として設定するオプションである. 初回のPushで指定すると, 次回以降は `git push` だけで送信できるようになる.

### .gitignore
これはコマンドではない. `.gitignore` は, Gitの管理対象から除外するファイルやディレクトリを指定するためのファイルである.

例えば, コンパイル結果や一時ファイル, 個人の設定ファイルなどを管理対象から除外できる.

```gitignore
# Java
*.class

# Build
build/
out/

# IDE
.idea/
.vscode/

# OS
.DS_Store
Thumbs.db
```

## 分かりにくいコマンドの違い
### git reset と git revert
どちらもコミットの変更を取り消すために利用するが, 履歴の扱いが異なる.

| コマンド | 動作 | 履歴 |
|---|---|---|
| `git reset` | 過去の状態に戻す | コミット履歴を書き換える |
| `git revert` | 変更を打ち消すコミットを作成する | コミット履歴を残す |

`git reset` はローカルでのコミット修正などに利用し, `git revert` は共有済みのコミットを安全に取り消したい場合に利用する.

### git fetch と git pull
どちらもリモートリポジトリから変更を取得するコマンドである.

| コマンド | 動作 |
|---|---|
| `git fetch` | 変更を取得するだけ |
| `git pull` | 変更を取得して現在のブランチに統合する |

取得した変更を確認してから統合したい場合は `git fetch` を利用する.

### git merge と git rebase
どちらもブランチの変更を統合するために利用する.

| コマンド | 動作 |
|---|---|
| `git merge` | ブランチを統合する |
| `git rebase` | コミット履歴を付け替える |

`merge` は元の分岐履歴を保持しやすく, `rebase` は履歴を直線的に整理できる. ただし, `rebase` はコミット履歴を書き換えるため, 複数人で共有しているブランチでは慎重に扱う必要がある.

## 基本的な開発フロー
Gitを利用した基本的な開発の流れを示す.

今回は, GitHub上のリポジトリに直接Pushする方法を利用するので十分ではないか. すなわち, Pull Requestを利用したコードレビューは行わず, 各自が変更をコミットして共有することを意味する.

### 1. リポジトリを取得する
```bash
git clone <repository-url>
cd <repository-name>
```

GitHubなどにあるリモートリポジトリをローカルに複製する. 最初に一度実行すればよく, 2回目以降は既存のローカルリポジトリを利用する.

もしここで, GitHubの認証を求められたら, [ここ](#githubの認証について) を参照.

### 2. 最新の変更を取得する
```bash
git pull
```

リモートリポジトリにある最新の変更を取得し, ローカルリポジトリに統合する.

複数人で開発している場合, 他の人が先に変更をPushしている可能性がある. 作業を始める前にPullすることで, 古い状態を基準に作業してしまうことを防ぐ.

### 3. ファイルを編集する
ソースコードなどを編集する.

### 4. 変更を確認する
```bash
git status
git diff
```

変更されたファイルや内容を確認する.

### 5. 変更をステージングする
```bash
git add .
```

コミットに含める変更を登録する.

### 6. コミットする
```bash
git commit -m "Commit message"
```

変更をローカルリポジトリに記録する.

### 7. リモートリポジトリの変更を確認する
```bash
git pull
```

作業中に他の人が変更をPushしている可能性があるため, Pushする前にも最新の変更を取得する.　変更が競合した場合は, コンフリクト (Conflict) を解消してからコミットやPushを行う.

もしここで, GitHubの認証を求められたら, [ここ](#githubの認証について) を参照.

### 8. リモートリポジトリに送信する
```bash
git push
```

ローカルリポジトリのコミットをGitHub上のリモートリポジトリに送信する.　これにより, 他のメンバーも自分の変更を取得できるようになる.

もしここで, GitHubの認証を求められたら, [ここ](#githubの認証について) を参照.

### Pull Requestについて
Pull Requestは, 自分の変更を別のブランチに取り込んでもらうための仕組みである. 一般的には, コードレビューや変更内容の確認を行ってからマージする場合に利用する.

今回は, 開発メンバーが同じリポジトリに対して直接Pushする運用とするため, Pull Requestは必須ではない.

ただし, 複数人が同じファイルを編集する場合や, 重要な変更を行う場合には, 事前にメンバー間で相談し, コンフリクトや意図しない変更に注意する必要がある.

### GitHubの認証について
#[この記事](https://qiita.com/YuukiYoshida/items/2e6b250d44bf1e0f5a0b)を参考にしてPersonal Access Tokenを用意し, パスワードとして入力することを勧めます.

記事と異なる点
- Resource owner：lookup-1922を選べばいいはず
- パーミッション
  - Add PermissionsからContentsを選択
  - AccessをRead and writeにする
