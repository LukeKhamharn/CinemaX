export interface PaymentMethod {
    cardNumber: string;
    paymentType: string;
    billingAddress: string | null;
}
