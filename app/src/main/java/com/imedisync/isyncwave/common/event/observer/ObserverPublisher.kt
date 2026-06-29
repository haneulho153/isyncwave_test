package com.imedisync.isyncwave.common.event.observer

import java.util.*

class ObserverPublisher : PublisherListener {
    var observers: ArrayList<ObserverListener>
    override fun add(observer: ObserverListener?) {
        observers.add(observer!!)
    }

    override fun delete(observer: ObserverListener?) {
        val observerIter = observers.iterator()
        while (observerIter.hasNext()) {
            val observerListener = observerIter.next()
            if (observerListener.javaClass.toString() == observer!!.javaClass.toString()) {
                observerIter.remove()
            }
        }
    }

    override fun deleteAll() {
        observers.clear()
    }

    override fun notifyObserver(observer: Class<*>?, objects: Array<Any>) {
        val observerIter: Iterator<ObserverListener> = (observers.clone() as ArrayList<ObserverListener>).iterator()
        while (observerIter.hasNext()) {
            val observerListener = observerIter.next()
            if (observerListener.javaClass.toString() == observer.toString()) observerListener.update(objects!!)
        }
    }

    override fun notifyAllObserver(objects: Array<Any>) {
        val observerIter: Iterator<ObserverListener> = (observers.clone() as ArrayList<ObserverListener>).iterator()
        while (observerIter.hasNext()) {
            val observerListener = observerIter.next()
            observerListener.update(objects!!)
        }
    }

    init {
        observers = ArrayList()
    }
}