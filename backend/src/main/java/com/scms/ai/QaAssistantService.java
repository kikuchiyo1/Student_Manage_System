package com.scms.ai;

import com.scms.common.Constants;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 智能问答助手服务（通用 AI 功能）
 * <p>
 * 轻量化关键词匹配知识库问答系统，支持所有角色使用：
 * 学生咨询选课规则/学分/成绩，教师咨询成绩录入/报表，管理员咨询数据运维/权限配置。
 * 实现 7×24 小时智能答疑，无需大模型部署。
 *
 * @author SCMS
 */
@Service
public class QaAssistantService {

    /** 知识库条目 */
    private static class FaqItem {
        String[] keywords;
        String[] roles; // 命中角色，含 ALL 表示通用
        String question;
        String answer;

        FaqItem(String[] keywords, String[] roles, String question, String answer) {
            this.keywords = keywords;
            this.roles = roles;
            this.question = question;
            this.answer = answer;
        }

        boolean matchRole(String role) {
            for (String r : roles) {
                if ("ALL".equals(r) || r.equals(role)) return true;
            }
            return false;
        }
    }

    private final List<FaqItem> knowledgeBase = new ArrayList<>();

    public QaAssistantService() {
        initKnowledgeBase();
    }

    private void initKnowledgeBase() {
        // ========== 通用问题 ==========
        knowledgeBase.add(new FaqItem(new String[]{"系统", "介绍", "什么"}, new String[]{"ALL"},
                "这是什么系统？",
                "本系统是《学生选课管理系统》，适配 openGauss 数据库，支持管理员、教师、学生三角色，"
                        + "并集成 AI 智能选课推荐、学情分析、数据运维等创新功能。"));

        knowledgeBase.add(new FaqItem(new String[]{"登录", "账号", "密码"}, new String[]{"ALL"},
                "如何登录？忘记密码怎么办？",
                "使用管理员分配的账号密码登录。默认密码为 123456。如忘记密码，请联系管理员在「用户管理」中重置。"));

        knowledgeBase.add(new FaqItem(new String[]{"角色", "权限", "区别"}, new String[]{"ALL"},
                "系统有哪些角色？",
                "系统分三角色：管理员（全量数据管理）、教师（授课与成绩管理）、学生（选课与成绩查询）。各角色菜单与权限隔离。"));

        // ========== 学生问题 ==========
        knowledgeBase.add(new FaqItem(new String[]{"选课", "规则", "怎么选", "如何选"}, new String[]{"STUDENT", "ALL"},
                "选课有什么规则？",
                "选课规则：1) 每学期选课学分上限为25学分；2) 不可重复选同一课程；3) 不可选时间冲突的课程；"
                        + "4) 课程容量满后无法选课；5) 未结课课程可退选。系统AI会自动检测冲突并预警。"));

        knowledgeBase.add(new FaqItem(new String[]{"退选", "退课", "取消"}, new String[]{"STUDENT", "ALL"},
                "如何退选课程？",
                "在「我的选课」页面，对未结课的课程点击「退选」即可。已结课或已退选的课程不可退选。退选后课程已选人数自动减少。"));

        knowledgeBase.add(new FaqItem(new String[]{"学分", "计算", "多少", "毕业"}, new String[]{"STUDENT", "ALL"},
                "学分怎么计算？毕业需要多少学分？",
                "每门课程有固定学分（1-5分），结课且成绩≥60分即获得该课程学分。建议每学期修15-25学分，"
                        + "本科毕业一般需修满约160学分，具体以培养方案为准。"));

        knowledgeBase.add(new FaqItem(new String[]{"成绩", "查询", "多少分", "查成绩"}, new String[]{"STUDENT", "ALL"},
                "怎么查询我的成绩？",
                "登录后进入「我的成绩」页面，可查看所有已结课课程的成绩、学分及学业成绩单，支持导出个人选课与成绩记录。"));

        knowledgeBase.add(new FaqItem(new String[]{"推荐", "AI", "课程推荐", "选什么课"}, new String[]{"STUDENT", "ALL"},
                "AI课程推荐怎么用？",
                "进入「AI课程推荐」页面，系统会根据您已修课程成绩、学业水平、选课热度智能推荐适配课程，并给出推荐理由与星级。"));

        knowledgeBase.add(new FaqItem(new String[]{"预警", "冲突", "风险", "超学分"}, new String[]{"STUDENT", "ALL"},
                "AI选课预警是什么？",
                "选课前系统AI会自动检测：时间冲突、学分超标、挂科重修、冷门/爆满课程等风险，弹窗预警并阻止违规选课。"));

        // ========== 教师问题 ==========
        knowledgeBase.add(new FaqItem(new String[]{"成绩", "录入", "怎么录", "登记"}, new String[]{"TEACHER", "ALL"},
                "如何录入学生成绩？",
                "进入「成绩录入」页面，选择您的授课课程，对学生逐一或批量录入成绩（0-100分）。录入后AI会自动校验成绩合理性。"));

        knowledgeBase.add(new FaqItem(new String[]{"名单", "选课学生", "谁选了"}, new String[]{"TEACHER", "ALL"},
                "怎么查看选课名单？",
                "在「选课名单」页面选择您的授课课程，即可查看该课程所有选课学生信息，含学号、姓名、班级。"));

        knowledgeBase.add(new FaqItem(new String[]{"报表", "导出", "下载", "成绩单"}, new String[]{"TEACHER", "ALL"},
                "如何导出成绩报表？",
                "在「成绩查询」页面查看课程成绩后，点击「导出」按钮可导出学生成绩报表（Excel/CSV格式）。"));

        knowledgeBase.add(new FaqItem(new String[]{"学情", "分析", "分布", "及格率"}, new String[]{"TEACHER", "ALL"},
                "AI学情分析怎么用？",
                "进入「AI学情分析」页面，选择课程后系统自动生成成绩分布（优秀率/及格率/挂科率）、标准差及教学建议报告。"));

        knowledgeBase.add(new FaqItem(new String[]{"薄弱", "重点关注", "学困生"}, new String[]{"TEACHER", "ALL"},
                "AI薄弱点识别是什么？",
                "系统基于学生历次成绩，智能筛查成绩波动大、挂科风险高的学生，生成重点关注名单，辅助针对性教学。"));

        // ========== 管理员问题 ==========
        knowledgeBase.add(new FaqItem(new String[]{"学生", "添加", "新增", "录入学生"}, new String[]{"ADMIN", "ALL"},
                "如何新增学生？",
                "在「学生管理」页面点击新增，填写学号、姓名、班级等信息。系统会自动创建登录账号（账号=学号，默认密码123456）。"));

        knowledgeBase.add(new FaqItem(new String[]{"教师", "添加", "新增"}, new String[]{"ADMIN", "ALL"},
                "如何新增教师？",
                "在「教师管理」页面新增教师，填写工号、姓名、院系等，系统自动创建账号（账号=工号，默认密码123456）。"));

        knowledgeBase.add(new FaqItem(new String[]{"课程", "开设", "录入课程"}, new String[]{"ADMIN", "ALL"},
                "如何录入新课程？",
                "在「课程管理」页面新增课程，填写课程编号、名称、学分、任课教师、容量、上课时间等，设置开放状态后学生即可选课。"));

        knowledgeBase.add(new FaqItem(new String[]{"权限", "配置", "菜单", "角色权限"}, new String[]{"ADMIN", "ALL"},
                "如何配置角色权限？",
                "系统通过 sys_permission 表控制各角色可见菜单。管理员可在数据库或「用户管理」中管理账号状态与密码重置。各角色菜单差异化展示，无越权操作。"));

        knowledgeBase.add(new FaqItem(new String[]{"运维", "异常", "数据问题", "修复"}, new String[]{"ADMIN", "ALL"},
                "AI数据运维怎么用？",
                "进入「AI异常筛查」页面，系统自动检测无效选课、虚假成绩、重复账号、异常退选等数据问题并标记整改提示；"
                        + "「AI权限校验」可检测越权操作与异常行为。"));

        knowledgeBase.add(new FaqItem(new String[]{"数据库", "opengauss", "部署", "备份"}, new String[]{"ADMIN", "ALL"},
                "数据库如何部署运维？",
                "本项目使用 openGauss 数据库，建表脚本位于 sql/01_schema.sql，初始化数据位于 sql/02_init_data.sql。"
                        + "支持通过 gsql 或 Data Studio 进行导入导出与运维操作，详见部署文档。"));

        knowledgeBase.add(new FaqItem(new String[]{"统计", "报告", "选课数据", "热度"}, new String[]{"ADMIN", "ALL"},
                "AI选课统计报告怎么查看？",
                "进入「AI数据运维」页面，系统自动生成全校选课热度、课程满意度、学分完成情况分析报告，辅助课程调整。"));
    }

    /**
     * 智能问答
     *
     * @param role     当前角色
     * @param question 用户问题
     * @return {answer, matched, suggestions}
     */
    public Map<String, Object> answer(String role, String question) {
        if (question == null || question.trim().isEmpty()) {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("answer", "请输入您的问题，例如：如何选课？怎么录入成绩？");
            r.put("matched", false);
            return r;
        }

        String q = question.toLowerCase();
        FaqItem best = null;
        int bestScore = 0;

        for (FaqItem item : knowledgeBase) {
            if (!item.matchRole(role)) continue;
            int score = 0;
            for (String kw : item.keywords) {
                if (q.contains(kw.toLowerCase())) {
                    score++;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                best = item;
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        if (best != null && bestScore > 0) {
            result.put("answer", best.answer);
            result.put("matchedQuestion", best.question);
            result.put("matched", true);
        } else {
            result.put("answer", "抱歉，我暂时无法理解您的问题。您可以尝试询问：选课规则、成绩录入、学分计算、数据运维、权限配置等问题。");
            result.put("matched", false);
        }
        // 推荐相关问题
        result.put("suggestions", suggestQuestions(role));
        return result;
    }

    /** 返回该角色的推荐问题列表 */
    private List<String> suggestQuestions(String role) {
        List<String> list = new ArrayList<>();
        for (FaqItem item : knowledgeBase) {
            if (item.matchRole(role) && list.size() < 6) {
                list.add(item.question);
            }
        }
        return list;
    }
}
