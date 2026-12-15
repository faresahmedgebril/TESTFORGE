package com.testforge.service;
import com.testforge.dao.*;
import com.testforge.datastructure.BinaryHeap;
import com.testforge.datastructure.CircularQueue;
import com.testforge.datastructure.DoublyLinkedList;
import com.testforge.datastructure.HashTable;
import com.testforge.model.*;
import com.testforge.util.PasswordHasher;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class WorkspaceService {
    private final SessionUser user;
    private final UserDAO users=new UserDAO();
    private final ProjectDAO projects=new ProjectDAO();
    private final RequirementDAO requirements=new RequirementDAO();
    private final TestCaseDAO testCases=new TestCaseDAO();
    private final TestSuiteDAO testSuites=new TestSuiteDAO();
    private final TestRunDAO testRuns=new TestRunDAO();
    private final DefectDAO defects=new DefectDAO();
    private final ReportDAO reports=new ReportDAO();
    private final AuditDAO audit=new AuditDAO();

    public WorkspaceService(SessionUser user){this.user=user;}
    public SessionUser user(){return user;}

    public List<Project> projects()throws SQLException{return projects.listForUser(user.userId(),user.isAdmin());}
    public List<UserAccount> users()throws SQLException{
        requireAdmin();return users.listUsers().stream()
            .map(u->new UserAccount(u.userId(),u.fullName(),u.email(),"",u.globalRole(),u.accountStatus())).toList();
    }
    public long createUser(String fullName,String email,char[] password,String role)throws SQLException{
        requireAdmin();require(fullName,"Full name");requireEmail(email);
        if(!Set.of("USER","ADMIN").contains(role))throw new IllegalArgumentException("Invalid global role.");
        String hash;
        try{hash=PasswordHasher.hash(password);}finally{java.util.Arrays.fill(password, (char) 0);}
        long id=users.createUser(fullName.trim(),email.trim().toLowerCase(Locale.ROOT),hash,role);
        audit.log(user.userId(),0,"USER",id,"CREATE");return id;
    }
    public void addProjectMember(long projectId,long memberId,String role)throws SQLException{
        if(!user.isAdmin())requireProjectRole(projectId,"PROJECT_MANAGER");
        if(!Set.of("PROJECT_MANAGER","TESTER","VIEWER").contains(role))
            throw new IllegalArgumentException("Invalid project role.");
        projects.addMember(projectId,memberId,role);
        audit.log(user.userId(),projectId,"PROJECT_MEMBER",memberId,"ROLE_"+role);
    }
    public Project createProject(String key,String name,String description)throws SQLException{
        requireAdmin();require(key,"Project key");require(name,"Project name");
        long id=projects.create(key.trim().toUpperCase(Locale.ROOT),name.trim(),blankToNull(description),user.userId());
        audit.log(user.userId(),id,"PROJECT",id,"CREATE");
        return projects.listForUser(user.userId(),true).stream().filter(p->p.projectId()==id).findFirst()
            .orElseThrow(()->new SQLException("Created project could not be reloaded."));
    }
    public List<Requirement> requirements(long projectId)throws SQLException{
        requireProjectRole(projectId,"PROJECT_MANAGER","TESTER","VIEWER");return requirements.list(projectId);
    }
    public long createRequirement(long projectId,String key,String title,String description,String priority)throws SQLException{
        requireProjectRole(projectId,"PROJECT_MANAGER","TESTER");
        require(key,"Requirement key");require(title,"Title");require(description,"Description");
        long id=requirements.create(projectId,key.trim(),title.trim(),description.trim(),priority,user.userId());
        audit.log(user.userId(),projectId,"REQUIREMENT",id,"CREATE");return id;
    }
    public List<TestSuite> testSuites(long projectId) throws SQLException {
        requireProjectRole(projectId, "PROJECT_MANAGER", "TESTER", "VIEWER");
        return testSuites.list(projectId);
    }
    public long createTestSuite(long projectId, String name, String description) throws SQLException {
        requireProjectRole(projectId, "PROJECT_MANAGER", "TESTER");
        require(name, "Suite name");
        long id = testSuites.create(projectId, name.trim(), blankToNull(description));
        audit.log(user.userId(), projectId, "TEST_SUITE", id, "CREATE");
        return id;
    }
    public boolean canManageProjectTeam(long projectId) throws SQLException {
        if (user.isAdmin()) return true;
        return projects.roleForUser(projectId, user.userId())
                .filter("PROJECT_MANAGER"::equals).isPresent();
    }
    public List<UserAccount> teamUserOptions(long projectId) throws SQLException {
        if (!canManageProjectTeam(projectId)) {
            throw new SecurityException("Only administrators and project managers can change team access.");
        }
        return users.listUsers().stream()
                .map(u -> new UserAccount(u.userId(), u.fullName(), u.email(), "",
                        u.globalRole(), u.accountStatus()))
                .toList();
    }

    public List<ProjectMember> projectMembers(long projectId) throws SQLException {
        requireProjectRole(projectId, "PROJECT_MANAGER", "TESTER", "VIEWER");
        return projects.listMembers(projectId);
    }

    public List<TestCase> testCases(long projectId)throws SQLException{
        requireProjectRole(projectId,"PROJECT_MANAGER","TESTER","VIEWER");return testCases.list(projectId);
    }
    public long createTestCase(long projectId,String key,String title,String preconditions,String expected,
                               String priority,String step,String testData,long suiteId,long requirementId)throws SQLException{
        requireProjectRole(projectId,"PROJECT_MANAGER","TESTER");
        require(key,"Case key");require(title,"Title");require(expected,"Expected result");
        if(suiteId<=0 || testSuites.projectIdForSuite(suiteId)!=projectId)
            throw new IllegalArgumentException("Select a test suite from the selected project.");
        if(requirementId>0 && requirements.projectIdForRequirement(requirementId)!=projectId)
            throw new IllegalArgumentException("The linked requirement must belong to the selected project.");
        DoublyLinkedList<String> stepDraft=new DoublyLinkedList<>();
        if(step!=null&&!step.isBlank())stepDraft.addLast(step.trim());
        long id=testCases.create(projectId,key.trim(),title.trim(),blankToNull(preconditions),expected.trim(),
            priority,stepDraft.isEmpty()?null:stepDraft.get(0),blankToNull(testData),suiteId,requirementId,user.userId());
        audit.log(user.userId(),projectId,"TEST_CASE",id,"CREATE");return id;
    }
    public List<TestRun> testRuns(long projectId)throws SQLException{
        requireProjectRole(projectId,"PROJECT_MANAGER","TESTER","VIEWER");return testRuns.list(projectId);
    }
    public long createRun(long projectId,String code,String name,String environment,String build)throws SQLException{
        requireProjectRole(projectId,"PROJECT_MANAGER","TESTER");
        require(code,"Run code");require(name,"Run name");require(environment,"Environment");
        long id=testRuns.create(projectId,code.trim(),name.trim(),environment.trim(),blankToNull(build),user.userId());
        audit.log(user.userId(),projectId,"TEST_RUN",id,"CREATE");return id;
    }
    public List<Long> addCasesToRun(long runId,List<Long> caseIds)throws SQLException{
        long projectId=testRuns.projectIdForRun(runId);requireProjectRole(projectId,"PROJECT_MANAGER","TESTER");
        HashTable<Long,TestCase> lookup=new HashTable<>();
        BinaryHeap<TestCase> priorityQueue=new BinaryHeap<>(Comparator
            .comparingInt((TestCase tc)->priorityRank(tc.priority())).thenComparingLong(TestCase::testCaseId));
        Set<Long> unique=new java.util.HashSet<>();
        for(Long id:caseIds){
            if(id==null||id<=0)throw new IllegalArgumentException("Test case IDs must be positive.");
            if(!unique.add(id))throw new IllegalArgumentException("Duplicate test case ID: "+id);
            TestCase tc=testCases.findById(id).orElseThrow(()->new IllegalArgumentException("Test case not found: "+id));
            if(tc.projectId()!=projectId)throw new IllegalArgumentException("All test cases must belong to the selected project.");
            lookup.put(id,tc);priorityQueue.offer(tc);
        }
        CircularQueue<TestCase> schedule=new CircularQueue<>();
        while(!priorityQueue.isEmpty())schedule.enqueue(priorityQueue.poll());
        List<Long> ids=new ArrayList<>();
        while(!schedule.isEmpty()){
            TestCase tc=schedule.dequeue();
            if(lookup.get(tc.testCaseId())==null)throw new IllegalStateException("In-memory case index is inconsistent.");
            ids.add(testRuns.addCase(runId,tc.testCaseId()));
        }
        audit.log(user.userId(),projectId,"TEST_RUN",runId,"CASES_ADDED");return ids;
    }
    public List<RunCase> runCases(long runId)throws SQLException{
        long projectId=testRuns.projectIdForRun(runId);
        requireProjectRole(projectId,"PROJECT_MANAGER","TESTER","VIEWER");return testRuns.listCases(runId);
    }
    public void executeCase(long runId,long runCaseId,String result,String actual,String notes)throws SQLException{
        long projectId=testRuns.projectIdForRun(runId);requireProjectRole(projectId,"PROJECT_MANAGER","TESTER");
        if(!Set.of("PASS","FAIL","BLOCKED").contains(result))throw new IllegalArgumentException("Choose PASS, FAIL or BLOCKED.");
        if("FAIL".equals(result)&&(actual==null||actual.isBlank())&&(notes==null||notes.isBlank()))
            throw new IllegalArgumentException("A failed test needs an actual result or execution note.");
        testRuns.recordResult(runCaseId,runId,result,blankToNull(actual),blankToNull(notes),user.userId());
        audit.log(user.userId(),projectId,"RUN_CASE",runCaseId,result);
    }
    public List<Defect> defects(long projectId)throws SQLException{
        requireProjectRole(projectId,"PROJECT_MANAGER","TESTER","VIEWER");return defects.list(projectId);
    }
    public long createDefect(long projectId,long sourceRunCaseId,String key,String title,String description,String steps,
                             String expected,String actual,String severity,String priority,String environment)throws SQLException{
        requireProjectRole(projectId,"PROJECT_MANAGER","TESTER");
        require(key,"Defect key");require(title,"Title");require(description,"Description");require(steps,"Reproduction steps");
        if(sourceRunCaseId>0){
            if(testRuns.projectIdForRunCase(sourceRunCaseId)!=projectId)
                throw new IllegalArgumentException("The linked failed execution must belong to the selected project.");
            if(!"FAIL".equals(testRuns.resultForRunCase(sourceRunCaseId)))
                throw new IllegalArgumentException("A linked execution must have FAIL result.");
        }
        long id=defects.create(projectId,key.trim(),sourceRunCaseId,title.trim(),description.trim(),steps.trim(),
            blankToNull(expected),blankToNull(actual),severity,priority,blankToNull(environment),user.userId());
        audit.log(user.userId(),projectId,"DEFECT",id,"CREATE");return id;
    }
    public void updateDefectStatus(long defectId,String next)throws SQLException{
        long projectId=defects.projectIdForDefect(defectId);requireProjectRole(projectId,"PROJECT_MANAGER","TESTER");
        DefectWorkflow.requireTransition(defects.currentStatus(defectId),next);
        defects.updateStatus(defectId,next);audit.log(user.userId(),projectId,"DEFECT",defectId,"STATUS_"+next);
    }
    public void addDefectComment(long defectId,String comment)throws SQLException{
        long projectId=defects.projectIdForDefect(defectId);requireProjectRole(projectId,"PROJECT_MANAGER","TESTER");
        require(comment,"Comment");defects.addComment(defectId,user.userId(),comment.trim());
        audit.log(user.userId(),projectId,"DEFECT",defectId,"COMMENT_ADDED");
    }
    public ProjectSummary report(long projectId)throws SQLException{
        requireProjectRole(projectId,"PROJECT_MANAGER","TESTER","VIEWER");return reports.summary(projectId);
    }
    private void requireProjectRole(long projectId,String... allowed)throws SQLException{
        if(user.isAdmin())return;
        String role=projects.roleForUser(projectId,user.userId()).orElseThrow(
            ()->new SecurityException("You are not a member of this project."));
        if(!Set.of(allowed).contains(role))throw new SecurityException("Your project role does not allow this action.");
    }
    private void requireAdmin(){if(!user.isAdmin())throw new SecurityException("Administrator access is required.");}
    private static int priorityRank(String p){return switch(p){case "CRITICAL"->0;case "HIGH"->1;case "MEDIUM"->2;default->3;};}
    private static void require(String v,String label){if(v==null||v.isBlank())throw new IllegalArgumentException(label+" is required.");}
    private static void requireEmail(String email){
        require(email,"Email");if(!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new IllegalArgumentException("Enter a valid email address.");
    }
    private static String blankToNull(String v){return v==null||v.isBlank()?null:v.trim();}
}
