# TQQQ 200MA Android Widget

- 홈 화면 위젯 하나로 TQQQ 종가, 200일 이동평균, 상단 엔벨로프(기본 10%)와 미니 차트를 보여줍니다.
- 데이터는 **이 저장소의 `data/tqqq.csv`** 파일을 원본으로 사용합니다. `yfinance`를 이용해 GitHub Actions가 매일 갱신합니다.
- APK는 GitHub Actions에서 빌드되어 작업 결과(artifact)로 제공됩니다.

## 빠른 시작 (Android Studio 없이)
1. 이 저장소를 **본인 계정으로** 업로드(혹은 fork) 합니다.
2. GitHub → Actions 탭에서 **Enable workflows**.
3. **Fetch TQQQ data** 워크플로를 먼저 수동 실행(workflow_dispatch)하여 `data/tqqq.csv`를 생성합니다.
4. **Build Android APK** 워크플로를 실행합니다.
5. 작업이 끝나면 **Artifacts**에서 `app-release.apk`를 다운로드하여 휴대폰에 설치합니다.
6. 홈 화면을 길게 눌러 **위젯** → **TQQQ 200MA 위젯** 추가.

### ENV 상단 퍼센트 변경
- 기본값은 10%입니다. GitHub → Repository → Settings → **Variables** → `ENV_PERCENT`(예: `0.12`)를 만들어두면
  다음 빌드부터 적용됩니다.

### 데이터 소스
- `yfinance`가 생성하는 CSV 헤더는 `Date,Open,High,Low,Close,Adj Close,Volume` 입니다.
- 앱은 이 CSV를 `https://raw.githubusercontent.com/<owner>/<repo>/refs/heads/main/data/tqqq.csv` 경로로 읽습니다.
  (CI가 자동으로 올바른 owner/repo 값을 빌드에 주입합니다)

### 수동 새로고침
- 위젯 상단 제목 또는 차트를 **탭**하면 즉시 새로고침 됩니다.

### 한계
- 위젯의 자동 주기 업데이트는 배터리/정책 이슈로 기본 제공하지 않습니다. 필요시 알람/WorkManager를 추가해 확장하세요.
- 차트는 간단한 Canvas 렌더링으로 120거래일을 표시하며, 200MA/ENV선은 수평선으로 표시됩니다.