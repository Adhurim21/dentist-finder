function PhoneNumber({ phone }: { phone: string }) {
    const digits = phone.replace(/\D/g, "").replace(/^1(?=\d{10}$)/, "")
    if (digits.length !== 10) return <>{phone}</>
    return <>{`${digits.slice(0, 3)}-${digits.slice(3, 6)}-${digits.slice(6)}`}</>
}

export default PhoneNumber
