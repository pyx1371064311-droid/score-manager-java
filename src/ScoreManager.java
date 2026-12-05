import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.*;
import java.util.Collections;
import java.util.Comparator;
import java.util.Vector;

public class ScoreManager extends JFrame {

    // 내부 클래스：학생 성적 엔티티 内部类：学生成绩实体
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

        // 총점 계산 计算总分
        public int getTotal() {
            return korean + english + math;
        }
        // 평균점수 平均分
        public double getAvg() {
            return getTotal() / 3.0;
        }

        public String getId() {return id;}
        public String getName() {return name;}
        public int getKorean() {return korean;}
        public int getEnglish() {return english;}
        public int getMath() {return math;}

        public void setName(String name) {this.name = name;}
        public void setKorean(int korean) {this.korean = korean;}
        public void setEnglish(int english) {this.english = english;}
        public void setMath(int math) {this.math = math;}

        // 파일에 저장할 한줄 텍스트 转为一行文本保存到文件
        public String toLine(){
            return id + "|" + name + "|" + korean + "|" + english + "|" + math;
        }
        // 텍스트 라인 파싱하여 학생 객체 생성 解析一行文本生成学生对象
        public static StudentScore parse(String line){
            String[] arr = line.split("\\|");
            return new StudentScore(arr[0],arr[1],Integer.parseInt(arr[2]),
                    Integer.parseInt(arr[3]),Integer.parseInt(arr[4]));
        }
    }

    private Vector<StudentScore> scoreList;
    private DefaultTableModel tableModel;
    private JTable table;

    private JTextField tfId, tfName, tfKor, tfEng, tfMath, tfSearch;
    private final String FILE_NAME = "score.txt";

    public ScoreManager() {
        setTitle("학생 성적 관리 시스템 / 学生成绩管理系统");
        setSize(820,600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        scoreList = new Vector<>();

        // ==========메뉴바 菜单栏==========
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("파일 / 文件");
        JMenuItem miSave = new JMenuItem("성적 저장 / 保存成绩");
        JMenuItem miLoad = new JMenuItem("성적 불러오기 / 加载成绩");
        JMenuItem miExit = new JMenuItem("종료 / 退出");
        fileMenu.add(miSave);
        fileMenu.add(miLoad);
        fileMenu.addSeparator();
        fileMenu.add(miExit);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);

        // 입력 패널 输入面板
        JPanel inputPanel = new JPanel(new GridLayout(2,10,4,4));
        inputPanel.setBorder(BorderFactory.createTitledBorder("학생 정보 입력 / 学生信息录入"));
        inputPanel.add(new JLabel("학번 / 学号"));
        tfId = new JTextField();
        inputPanel.add(tfId);
        inputPanel.add(new JLabel("이름 / 姓名"));
        tfName = new JTextField();
        inputPanel.add(tfName);
        inputPanel.add(new JLabel("국어 / 语文"));
        tfKor = new JTextField();
        inputPanel.add(tfKor);
        inputPanel.add(new JLabel("영어 / 英语"));
        tfEng = new JTextField();
        inputPanel.add(tfEng);
        inputPanel.add(new JLabel("수학 / 数学"));
        tfMath = new JTextField();
        inputPanel.add(tfMath);
        inputPanel.add(new JLabel("총점 / 总分"));
        tfMath = new JTextField();
        inputPanel.add(tfMath);
        // 버튼 패널 按钮面板
        JPanel btnPanel = new JPanel();
        JButton btnAdd = new JButton("추가 / 添加");
        JButton btnUpdate = new JButton("수정 / 修改");
        JButton btnDel = new JButton("삭제 / 删除");
        JButton btnSortAvg = new JButton("평균점 정렬 / 按平均分排序");
        JButton btnSortAvgDesc = new JButton("평균점 내림차순 / 平均分降序");
        JButton btnSortAvgAsc = new JButton("평균점 오름차순 / 平均分升序");
        JButton btnStat = new JButton("통계 / 成绩统计");
        JButton btnClear = new JButton("입력 초기화 / 清空输入");
        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDel);
        btnPanel.add(btnSortAvg);
        btnPanel.add(btnSortAvgDesc);
        btnPanel.add(btnSortAvgAsc);
        btnPanel.add(btnStat);
        btnPanel.add(btnClear);

        //검색 패널 搜索面板
        JPanel searchPanel = new JPanel();
        searchPanel.add(new JLabel("이름 검색 / 按姓名搜索："));
        tfSearch = new JTextField(14);
        JButton btnSearch = new JButton("검색 / 搜索");
        JButton btnShowAll = new JButton("전체보기 / 全部显示");
        searchPanel.add(tfSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnShowAll);

        //테이블 表格
        String[] column = {"학번(学号)","이름(姓名)","국어(语文)","영어(英语)","수학(数学)","총점(总分)","평균(平均分)"};
        tableModel = new DefaultTableModel(column,0){
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        JScrollPane scrollTable = new JScrollPane(table);

        //레이아웃 조립 组装布局
        Container c = getContentPane();
        c.setLayout(new BorderLayout());
        JPanel northPanel = new JPanel();
        northPanel.setLayout(new BoxLayout(northPanel,BoxLayout.Y_AXIS));
        northPanel.add(inputPanel);
        northPanel.add(btnPanel);
        northPanel.add(searchPanel);
        c.add(northPanel,BorderLayout.NORTH);
        c.add(scrollTable,BorderLayout.CENTER);

        //이벤트 바인딩 事件绑定
        miSave.addActionListener(e->saveToFile());
        miLoad.addActionListener(e->loadFromFile());
        miExit.addActionListener(e->System.exit(0));

        btnAdd.addActionListener(e->addStudent());
        btnUpdate.addActionListener(e->updateStudent());
        btnDel.addActionListener(e->deleteStudent());
        btnSortAvg.addActionListener(e->sortByAvg());
        btnStat.addActionListener(e->showStat());
        btnClear.addActionListener(e->clearInput());
        btnSearch.addActionListener(e->searchByName());
        btnShowAll.addActionListener(e->refreshTable(scoreList));

        //마우스 클릭 테이블 데이터 채우기 鼠标点击表格回填
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if(row >=0){
                    tfId.setText(table.getValueAt(row,0).toString());
                    tfName.setText(table.getValueAt(row,1).toString());
                    tfKor.setText(table.getValueAt(row,2).toString());
                    tfEng.setText(table.getValueAt(row,3).toString());
                    tfMath.setText(table.getValueAt(row,4).toString());
                }
            }
        });
        loadFromFile();
    }

    //학생 추가 添加学生
    private void addStudent(){
        String id = tfId.getText().trim();
        String name = tfName.getText().trim();
        int k, e, m;
        if(id.isEmpty() || name.isEmpty()){
            JOptionPane.showMessageDialog(this,"학번, 이름은 비울 수 없습니다 / 学号、姓名不能为空！");
            return;
        }
        try{
            k = Integer.parseInt(tfKor.getText().trim());
            e = Integer.parseInt(tfEng.getText().trim());
            m = Integer.parseInt(tfMath.getText().trim());
        }catch (NumberFormatException ex){
            JOptionPane.showMessageDialog(this,"성적은 숫자로 입력하세요 / 成绩必须是数字！");
            return;
        }
        if(k<0||k>100||e<0||e>100||m<0||m>100){
            JOptionPane.showMessageDialog(this,"점수 범위는 0~100 입니다 / 分数范围 0~100！");
            return;
        }
        //학번 중복 체크 学号查重
        for(StudentScore s : scoreList){
            if(s.getId().equals(id)){
                JOptionPane.showMessageDialog(this,"동일한 학번이 이미 존재합니다 / 该学号已存在！");
                return;
            }
        }
        StudentScore stu = new StudentScore(id,name,k,e,m);
        scoreList.add(stu);
        refreshTable(scoreList);
        clearInput();
        JOptionPane.showMessageDialog(this,"추가 성공 / 添加成功！");
    }

    //수정 修改
    private void updateStudent(){
        String id = tfId.getText().trim();
        String name = tfName.getText().trim();
        int k,e,m;
        if(id.isEmpty()){
            JOptionPane.showMessageDialog(this,"학번을 입력하세요, 테이블 클릭하면 자동 채워집니다 / 请输入学号！点击表格自动填充");
            return;
        }
        try{
            k = Integer.parseInt(tfKor.getText().trim());
            e = Integer.parseInt(tfEng.getText().trim());
            m = Integer.parseInt(tfMath.getText().trim());
        }catch (NumberFormatException ex){
            JOptionPane.showMessageDialog(this,"성적 형식 오류 / 成绩格式错误");
            return;
        }
        boolean find = false;
        for(StudentScore s : scoreList){
            if(s.getId().equals(id)){
                s.setName(name);
                s.setKorean(k);
                s.setEnglish(e);
                s.setMath(m);
                find = true;
                break;
            }
        }
        if(!find){
            JOptionPane.showMessageDialog(this,"해당 학번 학생을 찾을 수 없음 / 找不到该学号学生");
        }else{
            refreshTable(scoreList);
            clearInput();
            JOptionPane.showMessageDialog(this,"수정 완료 / 修改成功");
        }
    }

    //삭제 删除
    private void deleteStudent(){
        String id = tfId.getText().trim();
        if(id.isEmpty()) return;
        int index = -1;
        for(int i=0;i<scoreList.size();i++){
            if(scoreList.get(i).getId().equals(id)){
                index = i;
                break;
            }
        }
        if(index == -1){
            JOptionPane.showMessageDialog(this,"학생 정보를 찾지 못했습니다 / 未找到学生");
        }else{
            int res = JOptionPane.showConfirmDialog(this,"정말 삭제하시겠습니까? / 确定删除？");
            if(res == JOptionPane.YES_OPTION){
                scoreList.remove(index);
                refreshTable(scoreList);
                clearInput();
            }
        }
    }

    //평균점 기준 정렬 按平均分排序
    private void sortByAvg(){
        Collections.sort(scoreList, new Comparator<StudentScore>() {
            @Override
            public int compare(StudentScore o1, StudentScore o2) {
                return Double.compare(o2.getAvg(), o1.getAvg());
            }
        });
        refreshTable(scoreList);
        JOptionPane.showMessageDialog(this,"평균점 내림차순 정렬 완료 / 已按平均分降序排序！");
    }

    //성적 통계보기 成绩统计
    private void showStat(){
        if(scoreList.isEmpty()){
            JOptionPane.showMessageDialog(this,"학생 데이터가 없습니다 / 没有学生数据！");
            return;
        }
        int maxTotal = Integer.MIN_VALUE;
        int minTotal = Integer.MAX_VALUE;
        int sumTotal = 0;
        for(StudentScore s : scoreList){
            int t = s.getTotal();
            if(t>maxTotal) maxTotal = t;
            if(t<minTotal) minTotal = t;
            sumTotal += t;
        }
        double avgTotal = sumTotal / (double) scoreList.size();
        String info = "==== 성적 통계 / 成绩统计 ====\n"
                + "학생 수(学生人数)："+scoreList.size()+"\n"
                + "총점 최고점(总分最高分)："+maxTotal+"\n"
                + "총점 최저점(总分最低分)："+minTotal+"\n"
                + "전체 평균총점(全体平均总分)："+String.format("%.2f",avgTotal);
        JOptionPane.showMessageDialog(this,info);
    }

    //이름으로 검색 搜索姓名
    private void searchByName(){
        String key = tfSearch.getText().trim();
        Vector<StudentScore> result = new Vector<>();
        for(StudentScore s : scoreList){
            if(s.getName().contains(key)){
                result.add(s);
            }
        }
        refreshTable(result);
    }

    //테이블 새로고침 刷新表格
    private void refreshTable(Vector<StudentScore> list){
        tableModel.setRowCount(0);
        for(StudentScore s : list){
            Vector<Object> row = new Vector<>();
            row.add(s.getId());
            row.add(s.getName());
            row.add(s.getKorean());
            row.add(s.getEnglish());
            row.add(s.getMath());
            row.add(s.getTotal());
            row.add(String.format("%.2f",s.getAvg()));
            tableModel.addRow(row);
        }
    }

    //입력박스 초기화 清空输入框
    private void clearInput(){
        tfId.setText("");
        tfName.setText("");
        tfKor.setText("");
        tfEng.setText("");
        tfMath.setText("");
        tfSearch.setText("");
    }

    //파일로 저장 保存文件
    private void saveToFile(){
        try(BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))){
            for(StudentScore s : scoreList){
                bw.write(s.toLine());
                bw.newLine();
            }
            JOptionPane.showMessageDialog(this,"저장 성공 / 保存成功！");
        }catch (IOException e){
            JOptionPane.showMessageDialog(this,"저장 실패 / 保存失败！");
        }
    }

    //파일 불러오기 加载文件
    private void loadFromFile(){
        File f = new File(FILE_NAME);
        if(!f.exists()) return;
        scoreList.clear();
        try(BufferedReader br = new BufferedReader(new FileReader(f))){
            String line;
            while((line = br.readLine()) != null){
                scoreList.add(StudentScore.parse(line));
            }
            refreshTable(scoreList);
        }catch (IOException e){
            JOptionPane.showMessageDialog(this,"읽기 실패 / 读取失败");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(()->{
            new ScoreManager().setVisible(true);
        });
    }
}
