import { useAuth } from '../AuthContext'
import ChangePasswordForm from '../components/ChangePasswordForm'
import DeleteAccountForm from '../components/DeleteAccountForm'
import PageTitle from '../components/PageTitle'

export default function AccountPage() {
  const { account } = useAuth()

  return (
    <>
      <PageTitle>My account</PageTitle>
      <p>You are logged in as {account?.email}.</p>

      <section className="card">
        <h2>Change your password</h2>
        <ChangePasswordForm />
      </section>

      <section className="card">
        <h2>Download your data</h2>
        <p>A file with your email and all your trips.</p>
        <div>
          <a href="/api/me/export" download className="button">
            Download my data
          </a>
        </div>
      </section>

      <section className="card">
        <h2>Delete your account</h2>
        <p>This deletes your account, your trips and your fish. It can't be undone.</p>
        <DeleteAccountForm />
      </section>
    </>
  )
}
