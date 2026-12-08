package Controllers;

// 실제 로그 데이터를 출력하는 데에 활용되는 함수입니다.
public interface LogPrintable{ //호출자 클래스의 이름을 입력합니다.
    static final String RESET = "\u001B[0m";
    static final String RED = "\u001B[31m";
    static final String GREEN = "\u001B[32m";
    static final String YELLOW = "\u001B[33m";
    static final String BLUE = "\u001B[34m";
    static final String CYAN = "\u001B[36m";

    default String getCALLER() {
        return this.getClass().getSimpleName();
    }

    // true: 콘솔 출력에 색상을 추가합니다. false: 콘솔 출력에 색상을 제거합니다.
    default boolean isDebugColored(){
        return true;
    }

    default void printLog(String str) {
        if(isDebugColored())
            print(GREEN + "[" + getCALLER() + "]" + "LOG::"+str + RESET);
        else
            print("[" + getCALLER() + "]" + "LOG::"+str);
    }

    default void printInformation(String str) {
        if(isDebugColored())
            print(YELLOW + "[" + getCALLER() + "]" + "INFO::"+str + RESET);
        else
            print("[" + getCALLER() + "]" + "INFO::"+str);
    }

    default void printErrorLog(String str) {
        if(isDebugColored())
            print(RED + "[" + getCALLER() + "]" + "ERROR::" + str + RESET);
        else
            print("[" + getCALLER() + "]" + "ERROR::"+str);
    }

    //로그를 출력하는 방식에 대한 함수입니다.
    //System.out.println으로 콘솔에 출력할 수도 있지만, 파일에 출력할 수 있도록 함수를 수정할 수도 있습니다!
    default void print(String str){
        System.out.println(str);
    }
}
