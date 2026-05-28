package cn.wilmar.flowable.validate;

/**
 * @author zhouming
 */
public interface ValidGroup {

    interface Create extends ValidGroup {
    }

    interface Update extends ValidGroup {
    }

    interface Query extends ValidGroup {
    }

    interface Delete extends ValidGroup {
    }

}
