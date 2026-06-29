package com.imedisync.isyncwave.common.event.observer

interface ObserverListener {
    /***
     *
     * @param objects objects의 첫번째 인자는 update patten 을 정의한다.
     * ex1) text를 변경시 new Object[]{Constants.OBSERVER_PATTEN_UPDATE_TEXT,"testA"}
     * ex2) textcolor 변경시 new Object[]{Constants.OBSERVER_PATTEN_UPDATE_TEXT_COLOR,R.color,red}
     */
    fun update(objects: Array<Any>)
    fun settingPublisher(publisherListener: PublisherListener?)
}