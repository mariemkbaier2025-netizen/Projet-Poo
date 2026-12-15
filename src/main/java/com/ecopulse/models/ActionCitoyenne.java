package com.ecopulse.models;

import java.time.LocalDateTime;

public abstract class ActionCitoyenne {
    private String idAction;
    private LocalDateTime dateAction;
    protected int pointsGagnes;
    protected boolean validee;

    public ActionCitoyenne(String idAction, LocalDateTime dateAction) {
        this.idAction = idAction;
        this.dateAction = dateAction != null ? dateAction : LocalDateTime.now();
        this.pointsGagnes = 0;
        this.validee = false;
    } //7777

    public abstract int calculerPoints();

    public void validerAction() {
        if (!this.validee) {
            this.validee = true;
            this.pointsGagnes = calculerPoints();
        }
    }

    public String getIdAction() {
        return idAction;
    }

    public void setIdAction(String idAction) {
        this.idAction = idAction;
    }

    public LocalDateTime getDateAction() {
        return dateAction;
    }

    public void setDateAction(LocalDateTime dateAction) {
        this.dateAction = dateAction;
    }

    public int getPointsGagnes() {
        return pointsGagnes;
    }

    public void setPointsGagnes(int pointsGagnes) {
        this.pointsGagnes = pointsGagnes;
    }

    public boolean isValidee() {
        return validee;
    }

    public void setValidee(boolean validee) {
        this.validee = validee;
    }
}