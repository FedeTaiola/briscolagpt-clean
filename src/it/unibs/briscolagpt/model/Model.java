package it.unibs.briscolagpt.model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Classe base per tutti i modelli, fornendo supporto per l'osservazione dei cambiamenti delle proprietà.
 * Utilizza il pattern di progettazione "Property Change Listener" per notificare i cambiamenti.
 */
public abstract class Model {

    /**
     * Supporto per la gestione e notificazione dei cambiamenti delle proprietà.
     */
    protected PropertyChangeSupport propertyChangeSupport;

    /**
     * Costruttore di base per inizializzare il supporto per il cambiamento delle proprietà.
     */
    public Model() {
        propertyChangeSupport = new PropertyChangeSupport(this);
    }

    /**
     * Aggiunge un listener per ascoltare i cambiamenti delle proprietà.
     *
     * @param listener Il listener che desidera ascoltare i cambiamenti delle proprietà.
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        propertyChangeSupport.addPropertyChangeListener(listener);
    }

    /**
     * Rimuove un listener precedentemente aggiunto per non ricevere più notifiche sui cambiamenti delle proprietà.
     *
     * @param listener Il listener da rimuovere.
     */
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        propertyChangeSupport.removePropertyChangeListener(listener);
    }

    /**
     * Notifica i cambiamenti di una proprietà a tutti i listener registrati.
     *
     * @param propertyName Il nome della proprietà che è cambiata.
     * @param oldValue Il valore precedente della proprietà.
     * @param newValue Il nuovo valore della proprietà.
     */
    protected void firePropertyChange(String propertyName, Object oldValue, Object newValue) {
        propertyChangeSupport.firePropertyChange(propertyName, oldValue, newValue);
    }
}
