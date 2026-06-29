package com.imedisync.isyncwave.common.event.observer

interface PublisherListener {
    //옵저버를 등록한다.
    fun add(observer: ObserverListener?)

    //옵저버를 삭제한다.
    fun delete(observer: ObserverListener?)

    //모든 옵저버를 삭제한다.
    fun deleteAll()

    //옵저버에 알림을 보낸다.
    fun notifyObserver(observer: Class<*>?, Objects: Array<Any>)

    //모든 옵저버에 알림을 보낸다.
    fun notifyAllObserver(Objects: Array<Any>)
}