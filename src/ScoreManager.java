import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.*;
public class ScoreManager extends JFrame {
    // 내부 클래스：학생 성적 ｜内部类：学生成绩实体
    static class StudentScore {
        private String id;
        private String name;
        private int korean;
        private int english;
        private int math;
        public StudentScore(String id, String name, int korean, int english, int math) {
            this.id = id;
            this.name = name;
            this.korean = korean;
            this.english = english;
            this.math = math;
        }
        public String getId() {
            return id;
        }
        public String getName() {
            return name;
        }
        public int getKorean() {
            return korean;
        }
        public int getEnglish() {
            return english;
        }
        public int getMath() {
            return math;
        }
        // 총점 계산｜计算总分
        public int getTotal() {
            return korean + english + math;
        }
        // 평균점 계산｜计算平均分
        public double getAvg() {
            return getTotal() / 3.0;
        }
        public void setId(String id) {
            this.id = id;
        }
        public void setName(String name) {
            this.name = name;
        }
        public void setKorean(int korean) {
            this.korean = korean;
        }
        public void setEnglish(int english) {
            this.english = english;
        }
        public void setMath(int math) {
            this.math = math;
        }
        // 파일 저장용 한줄 문자｜转为一行用于文件保存
        public String toLine() {
            return id + "|" + name + "|" + korean + "|" + english + "|" + math;
        }
        // 텍스트 라인 파싱｜解析文本行生成对象
        public static StudentScore parse(String line) {
            String[] arr = line.split("\\|");
            return new StudentScore(arr[0], arr[1],
                    Integer.parseInt(arr[2]),
                    Integer.parseInt(arr[3]),
                    Integer.parseInt(arr[4]));
        }
    }
    // =========【멤버 변수 영역｜成员变量区域】=========
    private Vector<StudentScore> scoreList;
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField tfId, tfName, tfKor, tfEng, tfMath, tfSearch, tfTotalView;
    // ===== 추가：통계 라벨｜新增统计显示标签 =====
    private JLabel lblCount, lblAllTotal, lblAllAvg;
    private final String FILE_NAME = "score.txt";
    public ScoreManager() {
        setTitle("학생 성적 관리 시스템 / 学生成绩管理系统");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 740);
        setLocationRelativeTo(null);
        scoreList = new Vector<>();
        loadFromFile();
        // 테이블｜表格
        String[] columnNames = {"학번(学号)", "이름(姓名)", "국어(语文)", "영어(英语)", "수학(数学)", "총점(总分)", "평균(平均分)"};
        tableModel = new DefaultTableModel(columnNames, 0);
        table = new JTable(tableModel);
        // ========== 修改6：表格行高变大 ==========
        table.setRowHeight(24);

        JScrollPane scrollPane = new JScrollPane(table);
        // ===== 입력 패널：각 항목 한줄씩｜每个字段单独一行 =====
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.Y_AXIS));
        // ========= 标题居中 + 放大字体 =========
        TitledBorder titleBorder = BorderFactory.createTitledBorder("학생 정보 입력 / 学生信息录入");
        titleBorder.setTitleJustification(TitledBorder.CENTER);
        titleBorder.setTitleFont(new Font("Dialog", Font.BOLD, 16));
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
                titleBorder,
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        // 학번｜学号
        JPanel rowId = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        rowId.add(new JLabel("학번 / 学号"));
        tfId = new JTextField(14);
        rowId.add(tfId);
        inputPanel.add(rowId);
        // 이름｜姓名
        JPanel rowName = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        rowName.add(new JLabel("이름 / 姓名"));
        tfName = new JTextField(14);
        rowName.add(tfName);
        inputPanel.add(rowName);
        // 국어｜语文
        JPanel rowKor = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        rowKor.add(new JLabel("국어 / 语文"));
        tfKor = new JTextField(14);
        rowKor.add(tfKor);
        inputPanel.add(rowKor);
        // 영어｜英语
        JPanel rowEng = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        rowEng.add(new JLabel("영어 / 英语"));
        tfEng = new JTextField(14);
        rowEng.add(tfEng);
        inputPanel.add(rowEng);
        // 수학｜数学
        JPanel rowMath = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        rowMath.add(new JLabel("수학 / 数学"));
        tfMath = new JTextField(14);
        rowMath.add(tfMath);
        inputPanel.add(rowMath);
        // 총점｜总分（읽기전용｜只读）
        JPanel rowTotal = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        rowTotal.add(new JLabel("총점 / 总分"));
        tfTotalView = new JTextField(14);
        tfTotalView.setEditable(false);
        rowTotal.add(tfTotalView);
        inputPanel.add(rowTotal);
        // 버튼 패널｜按钮面板
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdd = new JButton("추가 / 添加");
        JButton btnUpdate = new JButton("수정 / 修改");
        JButton btnDelete = new JButton("삭제 / 删除");
        // ========= 修改4：按钮文字改为学号排序 =========
        JButton btnSortDesc = new JButton("학번 정렬 / 学号降序");
        JButton btnSortAsc = new JButton("학번 정렬 / 学号升序");
        JButton btnClear = new JButton("초기화 / 清空");
        // ===== 새 버튼 추가｜新增按钮：전체 데이터 초기화｜全部清空数据 =====
        JButton btnClearAllData = new JButton("전체비우기 / 清空全部数据");
        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnSortDesc);
        btnPanel.add(btnSortAsc);
        btnPanel.add(btnClear);
        btnPanel.add(btnClearAllData);
        // 검색 패널｜搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("이름 검색 / 按姓名搜索："));
        tfSearch = new JTextField(12);
        JButton btnSearch = new JButton("검색 / 搜索");
        JButton btnShowAll = new JButton("전체보기 / 全部显示");
        searchPanel.add(tfSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnShowAll);
        // ===== 통계 패널 추가｜新增统计面板 =====
        JPanel statPanel = new JPanel(new FlowLayout(FlowLayout.LEFT,15,4));
        statPanel.setBorder(BorderFactory.createTitledBorder("통계정보 / 统计信息"));
        lblCount = new JLabel("학생수：0 명｜学生数：0人");
        lblAllTotal = new JLabel("전체총점：0｜全班总分：0");
        lblAllAvg = new JLabel("전체평균：0.00｜全班平均分：0.00");
        statPanel.add(lblCount);
        statPanel.add(lblAllTotal);
        statPanel.add(lblAllAvg);
        // 전체 배치｜整体布局
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.NORTH);
        topPanel.add(btnPanel, BorderLayout.CENTER);
        topPanel.add(searchPanel, BorderLayout.SOUTH);
        JPanel wholeTop = new JPanel(new BorderLayout());
        wholeTop.add(topPanel,BorderLayout.NORTH);
        wholeTop.add(statPanel,BorderLayout.SOUTH);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(wholeTop, BorderLayout.NORTH);
        getContentPane().add(scrollPane, BorderLayout.CENTER);
        // ===== 이벤트 바인딩｜绑定事件 =====
        // 점수 입력 시 총점 자동계산｜输入分数自动计算总分
        tfKor.addActionListener(e -> calcTotalOnInput());
        tfEng.addActionListener(e -> calcTotalOnInput());
        tfMath.addActionListener(e -> calcTotalOnInput());
        btnAdd.addActionListener(e -> addStudent());
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());
        btnSortDesc.addActionListener(e -> sortByIdDesc());
        btnSortAsc.addActionListener(e -> sortByIdAsc());
        btnClear.addActionListener(e -> clearInput());
        btnSearch.addActionListener(e -> searchByName());
        btnShowAll.addActionListener(e -> showAll());
        // ===== 새 이벤트｜新增事件：清空全部数据 =====
        btnClearAllData.addActionListener(e -> clearAllData());
        // 테이블 클릭 데이터 채우기｜点击表格回填数据
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    tfId.setText(table.getValueAt(row, 0).toString());
                    tfName.setText(table.getValueAt(row, 1).toString());
                    tfKor.setText(table.getValueAt(row, 2).toString());
                    tfEng.setText(table.getValueAt(row, 3).toString());
                    tfMath.setText(table.getValueAt(row, 4).toString());
                    calcTotalOnInput();
                }
            }
        });
        refreshTable();
        updateStat(); // 최초 통계 갱신｜初始化统计
    }
    // 총점 계산 메소드｜计算总分
    private void calcTotalOnInput() {
        String korStr = tfKor.getText().trim();
        String engStr = tfEng.getText().trim();
        String mathStr = tfMath.getText().trim();
        try {
            int k = Integer.parseInt(korStr);
            int e = Integer.parseInt(engStr);
            int m = Integer.parseInt(mathStr);
            int total = k + e + m;
            tfTotalView.setText(String.valueOf(total));
        } catch (NumberFormatException ex) {
            tfTotalView.setText("");
        }
    }
    // ===== 점수 유효성 검사(0~100)｜分数校验0‑100 新增메서드 =====
    private boolean isValidScore(int score){
        return score >=0 && score <=100;
    }
    // ===== 통계 갱신｜更新统计信息 新增메서드 =====
    private void updateStat(){
        int count = scoreList.size();
        int sumTotal =0;
        for(StudentScore s : scoreList){
            sumTotal += s.getTotal();
        }
        double avgAll = count ==0 ? 0.0 : (double)sumTotal / count /3.0;
        lblCount.setText("학생수："+count+" 명｜学生数："+count+"人");
        lblAllTotal.setText("전체총점："+sumTotal+"｜全班总分："+sumTotal);
        lblAllAvg.setText(String.format("전체평균：%.2f｜全班平均分：%.2f",avgAll,avgAll));
    }
    // ===== 전체 데이터 삭제｜清空全部数据 新增메서드 =====
    private void clearAllData(){
        int res = JOptionPane.showConfirmDialog(this,"정말 모든 데이터를 지우시겠습니까?\n确定要删除全部学生数据吗?","확인｜确认",JOptionPane.YES_NO_OPTION);
        if(res == JOptionPane.YES_OPTION){
            scoreList.clear();
            saveToFile();
            refreshTable();
            clearInput();
            updateStat();
        }
    }
    // 테이블 갱신｜刷新表格
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (StudentScore s : scoreList) {
            Vector<Object> row = new Vector<>();
            row.add(s.getId());
            row.add(s.getName());
            row.add(s.getKorean());
            row.add(s.getEnglish());
            row.add(s.getMath());
            row.add(s.getTotal());
            row.add(String.format("%.2f", s.getAvg()));
            tableModel.addRow(row);
        }
        updateStat(); // 테이블 갱신시 통계도 갱신｜刷新同时更新统计
    }
    // 파일 불러오기｜读取文件
    private void loadFromFile() {
        scoreList.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                scoreList.add(StudentScore.parse(line));
            }
        } catch (IOException e) {
            // 파일이 없으면 무시｜文件不存在直接忽略
        }
    }
    // 파일 저장｜保存文件
    private void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (StudentScore s : scoreList) {
                pw.println(s.toLine());
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "파일 저장 실패 / 文件保存失败！");
        }
    }
    // 학생 추가｜添加学生
    private void addStudent() {
        try {
            String id = tfId.getText().trim();
            String name = tfName.getText().trim();
            // ========= 修改5：学号、姓名非空校验 =========
            if(id.isEmpty()){
                JOptionPane.showMessageDialog(this,"학번을 입력하세요 / 学号不能为空");
                return;
            }
            if(name.isEmpty()){
                JOptionPane.showMessageDialog(this,"이름을 입력하세요 / 姓名不能为空");
                return;
            }

            int k = Integer.parseInt(tfKor.getText().trim());
            int e = Integer.parseInt(tfEng.getText().trim());
            int m = Integer.parseInt(tfMath.getText().trim());
            // ===== 추가：점수 범위 검사｜分数范围校验 =====
            if(!isValidScore(k) || !isValidScore(e) || !isValidScore(m)){
                JOptionPane.showMessageDialog(this,"점수는 0~100 사이만 가능합니다\n成绩必须在0‑100之间");
                return;
            }
            // ===== 추가：학번 중복검사｜学号重复校验 =====
            for(StudentScore s : scoreList){
                if(s.getId().equals(id)){
                    JOptionPane.showMessageDialog(this,"이미 존재하는 학번입니다\n该学号已经存在！");
                    return;
                }
            }
            scoreList.add(new StudentScore(id, name, k, e, m));
            refreshTable();
            saveToFile();
            clearInput();
            JOptionPane.showMessageDialog(this, "추가 성공 / 添加成功！");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "입력값 확인 / 请检查输入内容！");
        }
    }
    // 학생 수정｜修改学生
    private void updateStudent() {
        try {
            String id = tfId.getText().trim();
            String name = tfName.getText().trim();
            // ========= 修改5：学号、姓名非空校验 =========
            if(id.isEmpty()){
                JOptionPane.showMessageDialog(this,"학번을 입력하세요 / 学号不能为空");
                return;
            }
            if(name.isEmpty()){
                JOptionPane.showMessageDialog(this,"이름을 입력하세요 / 姓名不能为空");
                return;
            }

            int k = Integer.parseInt(tfKor.getText().trim());
            int e = Integer.parseInt(tfEng.getText().trim());
            int m = Integer.parseInt(tfMath.getText().trim());
            // ===== 점수 범위 검사｜分数校验 =====
            if(!isValidScore(k) || !isValidScore(e) || !isValidScore(m)){
                JOptionPane.showMessageDialog(this,"점수는 0~100 사이만 가능합니다\n成绩必须在0‑100之间");
                return;
            }
            boolean find = false;
            for (StudentScore s : scoreList) {
                if (s.getId().equals(id)) {
                    s.setName(name);
                    s.setKorean(k);
                    s.setEnglish(e);
                    s.setMath(m);
                    find = true;
                    break;
                }
            }
            if (find) {
                refreshTable();
                saveToFile();
                clearInput();
                JOptionPane.showMessageDialog(this, "수정 성공 / 修改成功！");
            } else {
                JOptionPane.showMessageDialog(this, "해당 학번 없음 / 找不到该学号！");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "입력값 확인 / 请检查输入内容！");
        }
    }
    // 학생 삭제｜删除学生
    private void deleteStudent() {
        String id = tfId.getText().trim();
        boolean ok = scoreList.removeIf(s -> s.getId().equals(id));
        if (ok) {
            refreshTable();
            saveToFile();
            clearInput();
            JOptionPane.showMessageDialog(this, "삭제 성공 / 删除成功！");
        } else {
            JOptionPane.showMessageDialog(this, "해당 학번 없음 / 找不到该学号！");
        }
    }

    // ========= 修改4：按学号降序 =========
    private void sortByIdDesc() {
        Collections.sort(scoreList, (a, b) -> b.getId().compareTo(a.getId()));
        refreshTable();
    }
    // ========= 修改4：按学号升序 =========
    private void sortByIdAsc() {
        Collections.sort(scoreList, (a, b) -> a.getId().compareTo(b.getId()));
        refreshTable();
    }

    // 입력창 초기화｜清空输入框
    private void clearInput() {
        tfId.setText("");
        tfName.setText("");
        tfKor.setText("");
        tfEng.setText("");
        tfMath.setText("");
        tfSearch.setText("");
        tfTotalView.setText("");
    }
    // 이름으로 검색｜按姓名+学号搜索（修改7）
    private void searchByName() {
        String key = tfSearch.getText().trim();
        Vector<StudentScore> temp = new Vector<>();
        for (StudentScore s : scoreList) {
            //同时匹配学号、姓名
            if (s.getName().contains(key) || s.getId().contains(key)) {
                temp.add(s);
            }
        }
        showTempTable(temp);
    }
    // 전체 데이터 보기｜显示全部
    private void showAll() {
        refreshTable();
    }
    // 검색결과 테이블 출력｜展示搜索结果
    private void showTempTable(Vector<StudentScore> list) {
        tableModel.setRowCount(0);
        for (StudentScore s : list) {
            Vector<Object> row = new Vector<>();
            row.add(s.getId());
            row.add(s.getName());
            row.add(s.getKorean());
            row.add(s.getEnglish());
            row.add(s.getMath());
            row.add(s.getTotal());
            row.add(String.format("%.2f", s.getAvg()));
            tableModel.addRow(row);
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ScoreManager frame = new ScoreManager();
            frame.setVisible(true);
        });
    }
}
