/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package  emam1999.emamfx;

/**
 * @author MOHAMMED
 */
public enum Icon {

    WHATSAPP,
    FACEBOOK,
    GITHUB,
    MENU,
    LOGOUT,
    AVATAR,
    COMPANY,
    OUTLINE,
    PACKAGE,
    PEOPLE,
    BUY,
    CALCULATOR,
    HANDSHAKE,
    HELP,
    INVOICE,
    OPENED_FOLDER,
    PRODUCT,
    PURCHASE_ORDER,
    REPORTS,
    SALE,
    SETTINGS,
    WAREHOUSE,
    EYE,
    EDIT,
    ADD,
    DELETE,
    EXPORT_CSV,
    BOX,
    FOLDER,
    DEBT,
    WALLET,
    MONEY,
    USER,
    SHOPPING_CART,
    PRICING,
    TRANSLATION,
    TRUCK ,
    PAYMENT ,
    WORK ,
    DOWNLOAD,
    UPLOAD;


    public String getPath() {
        return "/resources/icons/" + name().toLowerCase() + ".png";
    }


    @Override
    public String toString() {
        return name();
    }

}
